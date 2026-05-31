package com.carefinder.practitioner.search.application.port.out

import com.carefinder.practitioner.search.domain.model.PageRequest
import com.carefinder.practitioner.search.domain.model.PageResult
import com.carefinder.practitioner.search.domain.model.PractitionerSearchResult
import com.carefinder.practitioner.search.domain.model.SearchCriteria

interface PractitionerSearchRepository {
    fun search(criteria: SearchCriteria, pageRequest: PageRequest): PageResult<PractitionerSearchResult>
}

