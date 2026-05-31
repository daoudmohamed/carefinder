package com.carefinder.practitioner.search.application.service

import com.carefinder.practitioner.search.application.port.`in`.SearchPractitionersUseCase
import com.carefinder.practitioner.search.application.port.out.PractitionerSearchRepository
import com.carefinder.practitioner.search.domain.model.PageRequest
import com.carefinder.practitioner.search.domain.model.PageResult
import com.carefinder.practitioner.search.domain.model.PractitionerSearchResult
import com.carefinder.practitioner.search.domain.model.SearchCriteria
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class SearchPractitionersService(
    private val practitionerSearchRepository: PractitionerSearchRepository
) : SearchPractitionersUseCase {
    override fun search(criteria: SearchCriteria, pageRequest: PageRequest): PageResult<PractitionerSearchResult> =
        practitionerSearchRepository.search(criteria, pageRequest)
}

