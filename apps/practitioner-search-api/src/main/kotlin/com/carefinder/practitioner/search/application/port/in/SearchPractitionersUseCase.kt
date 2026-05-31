package com.carefinder.practitioner.search.application.port.`in`

import com.carefinder.practitioner.search.domain.model.PageRequest
import com.carefinder.practitioner.search.domain.model.PageResult
import com.carefinder.practitioner.search.domain.model.PractitionerSearchResult
import com.carefinder.practitioner.search.domain.model.SearchCriteria

interface SearchPractitionersUseCase {
    fun search(criteria: SearchCriteria, pageRequest: PageRequest): PageResult<PractitionerSearchResult>
}

