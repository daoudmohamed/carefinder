package com.carefinder.practitioner.indexer.integration

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager

class PractitionerIndexerTestResource : QuarkusTestResourceLifecycleManager {
    override fun start(): MutableMap<String, String> = mutableMapOf()
    override fun stop() = Unit
}

