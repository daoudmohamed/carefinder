package com.carefinder.practitioner.indexer.integration.support

import org.awaitility.kotlin.await
import java.time.Duration

object AwaitilitySupport {
    val defaultTimeout: Duration = Duration.ofSeconds(30)
    val defaultPollInterval: Duration = Duration.ofMillis(250)

    fun untilAsserted(assertion: () -> Unit) {
        await.atMost(defaultTimeout)
            .pollInterval(defaultPollInterval)
            .untilAsserted(assertion)
    }
}
