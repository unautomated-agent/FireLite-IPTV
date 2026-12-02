package dev.firetvlite.iptv.playback

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Walks a list of channels and probes them one at a time. It never opens a connection on its own: every probe
 * runs inside [connection], which [PlaybackController] backs with the same gate and session as playback, and
 * only after [settle] has waited for the previous connection to be closed. Must be used from the main thread.
 */
internal class ChannelHealthRunner(
    private val scope: CoroutineScope,
    private val probe: (StreamRequest, (okhttp3.Call?) -> Unit, () -> Unit) -> String?,
    private val result: (StreamRequest, String?) -> Unit,
    private val summary: (String) -> Unit,
    private val started: () -> Unit,
    /** Waits until the previous connection is closed on both sides. */
    private val settle: suspend () -> Unit,
    /** Runs the block while holding the single provider connection of the given session. */
    private val connection: (session: Long, block: () -> String?) -> String?,
) {
    var job: Job? = null
        private set
    @Volatile private var call: okhttp3.Call? = null
    private var generation = 0L
    private val mutable = MutableStateFlow(ChannelCheckProgress())
    val progress: StateFlow<ChannelCheckProgress> = mutable.asStateFlow()

    /** [previous] is the check that was running before the caller stopped everything; this one starts after it ended. */
    fun start(scopeName: String, total: Int, session: Long, previous: Job?, load: suspend (Int) -> StreamRequest?) {
        val generation = ++generation
        mutable.value = ChannelCheckProgress(running = true, scope = DeadChannels.safeName(scopeName), total = total)
        started()
        publish("running")
        job = scope.launch(start = CoroutineStart.LAZY) {
            try {
                previous?.join()
                for (index in 0 until total) {
                    ensureActive()
                    val channel = withContext(Dispatchers.IO) { load(index) } ?: throw IOException("Channel unavailable")
                    mutable.value = mutable.value.copy(current = DeadChannels.safeName(channel.channelName, channel.url))
                    settle()
                    val reason = withContext(Dispatchers.IO) {
                        connection(session) { probe(channel, { call = it }, { ensureActive() }) }
                    }
                    ensureActive()
                    result(channel, reason)
                    val current = mutable.value
                    mutable.value = current.copy(checked = current.checked + 1,
                        dead = current.dead + if (reason == null) 0 else 1,
                        healthy = current.healthy + if (reason == null) 1 else 0)
                    publish("running")
                    if (index + 1 < total) delay(2_000)
                }
                mutable.value = mutable.value.copy(complete = true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.value = mutable.value.copy(error = true)
            } finally {
                if (generation == this@ChannelHealthRunner.generation) {
                    mutable.value = mutable.value.copy(running = false, current = "")
                    publish(if (mutable.value.complete) "complete" else "stopped")
                }
            }
        }
        job?.start()
    }

    fun stop() {
        job?.cancel()
        val call = call
        if (call != null) scope.launch(Dispatchers.IO) { call.cancel() }
        mutable.value = mutable.value.copy(running = false)
    }

    private fun publish(outcome: String) {
        val current = mutable.value
        val time = java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm")
            .withZone(java.time.ZoneId.of("Europe/Warsaw")).format(java.time.Instant.now())
        summary("$time · ${utf8Limit(current.scope, 18)} · ${current.checked}/${current.total} · martwe ${current.dead} · $outcome")
    }
}
