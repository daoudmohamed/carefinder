package com.carefinder.practitioner.search.integration

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager

class PractitionerSearchTestResource : QuarkusTestResourceLifecycleManager {
    override fun start(): MutableMap<String, String> = mutableMapOf()
    override fun stop() = Unit
}

