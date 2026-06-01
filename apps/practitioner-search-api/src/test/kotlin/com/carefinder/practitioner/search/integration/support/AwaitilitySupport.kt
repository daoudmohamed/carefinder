package com.carefinder.practitioner.search.integration.support

import org.awaitility.kotlin.await
import java.time.Duration

object AwaitilitySupport {
    val defaultTimeout: Duration = Duration.ofSeconds(20)
    val defaultPollInterval: Duration = Duration.ofMillis(250)

    fun untilAsserted(assertion: () -> Unit) {
        await.atMost(defaultTimeout)
            .pollInterval(defaultPollInterval)
            .untilAsserted(assertion)
    }
}
