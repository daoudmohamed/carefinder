package com.carefinder.e2e.support

import org.awaitility.kotlin.await
import java.time.Duration

object AwaitilitySupport {
    private val timeout: Duration = Duration.ofSeconds(90)
    private val pollInterval: Duration = Duration.ofMillis(500)

    fun untilAsserted(assertion: () -> Unit) {
        await.atMost(timeout)
            .pollInterval(pollInterval)
            .untilAsserted(assertion)
    }
}
