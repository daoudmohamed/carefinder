package com.carefinder.practitioner.api.integration

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager

class PractitionerApiTestResource : QuarkusTestResourceLifecycleManager {
    override fun start(): MutableMap<String, String> = mutableMapOf()
    override fun stop() = Unit
}

