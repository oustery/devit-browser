package com.opensource.devsurf.web

import com.opensource.devsurf.core.NetworkRequest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class BrowserBusTest {
    @Test fun navigationEventsSurviveANetworkFlood() = runBlocking {
        val bus = BrowserBus()
        val finished = CompletableDeferred<BrowserEvent.PageFinished>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            bus.events.collect { if (it is BrowserEvent.PageFinished) finished.complete(it) }
        }
        repeat(1000) { index -> bus.emit(BrowserEvent.Network("tab", NetworkRequest(index.toLong(), url = "https://example.com/$index"))) }
        bus.emit(BrowserEvent.PageFinished("tab", "https://example.com"))
        assertEquals("https://example.com", withTimeout(3000) { finished.await() }.url)
        job.cancel()
    }
}
