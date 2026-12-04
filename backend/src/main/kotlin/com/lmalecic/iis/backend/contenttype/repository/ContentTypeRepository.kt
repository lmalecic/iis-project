package com.lmalecic.iis.backend.contenttype.repository

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ContentTypeRepository : JpaRepository<ContentType, String> {
}