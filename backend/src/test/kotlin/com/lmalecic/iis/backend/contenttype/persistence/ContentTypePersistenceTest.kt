package com.lmalecic.iis.backend.contenttype.persistence

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.defaultValue.SymbolArrayDefaultValue
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolField
import com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults.SymbolArrayLocaleDefaults
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetFileSizeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetImageDimensionsRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkMimetypeGroupRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RegexRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextAssetNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextEntryNodeRestriction
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodeLinkContentTypeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RichTextNodesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SizeRule
import com.lmalecic.iis.backend.contenttype.service.JpaContentTypeService
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.dto.contenttype.defaultValues.StringArrayDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.defaultValues.StringDefaultValuesDto
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.rule.AssetFileSizeRuleDto
import com.lmalecic.iis.dto.contenttype.rule.AssetImageDimensionsRuleDto
import com.lmalecic.iis.dto.contenttype.rule.ImageDimensionBoundsDto
import com.lmalecic.iis.dto.contenttype.rule.LinkContentTypeRuleDto
import com.lmalecic.iis.dto.contenttype.rule.LinkMimetypeGroupRuleDto
import com.lmalecic.iis.dto.contenttype.rule.Mimetype
import com.lmalecic.iis.dto.contenttype.rule.RegexRuleDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextAssetNodeRestrictionDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextEntryNodeRestrictionDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextNodesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.SizeRuleDto
import com.lmalecic.iis.dto.contenttype.validations.AssetValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.RichTextValidationsDto
import com.lmalecic.iis.dto.contenttype.validations.SymbolValidationsDto
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import java.math.BigInteger
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@DataJpaTest(properties = [
    "app.useContentfulApi=false",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:content_type_persistence",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
])
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Import(JpaContentTypeService::class)
class ContentTypePersistenceTest @Autowired constructor(
    private val service: JpaContentTypeService,
    private val entityManager: EntityManager,
) {
    private val contentTypeId = "persistenceTest"
    private val en = Locale.forLanguageTag("en-US")
    private val hr = Locale.forLanguageTag("hr-HR")
    private val de = Locale.forLanguageTag("de-DE")

    @Test
    fun `removing an entire validation embeddable deletes all associated rules`() {
        val original = create<AssetField>(asset(AssetValidationsDto(
            fileSize = AssetFileSizeRuleDto(min = BigInteger.ONE, max = BigInteger.valueOf(4096)),
            imageDimensions = AssetImageDimensionsRuleDto(width = ImageDimensionBoundsDto(min = 100)),
            linkMimetypeGroup = LinkMimetypeGroupRuleDto(mimetypes = mutableSetOf(Mimetype.IMAGE)),
        )))
        val id = assertNotNull(original.id)
        val validations = assertNotNull(original.validations)
        assertEquals(id, assertNotNull(validations.fileSize).fieldId)
        assertEquals(id, assertNotNull(validations.imageDimensions).fieldId)
        assertEquals(id, assertNotNull(validations.linkMimetypeGroup).fieldId)

        val updated = update<AssetField>(asset(null))

        assertEquals(id, updated.id)
        assertAll(
            "Asset validation rules must be removed from both the reloaded graph and database",
            { assertNull(updated.validations?.fileSize, "File size still associated") },
            { assertNull(updated.validations?.imageDimensions, "Image dimensions still associated") },
            { assertNull(updated.validations?.linkMimetypeGroup, "Mimetype group still associated") },
            { assertNull(entityManager.find(AssetFileSizeRule::class.java, id), "File size row still exists") },
            { assertNull(entityManager.find(AssetImageDimensionsRule::class.java, id), "Image dimensions row still exists") },
            { assertNull(entityManager.find(LinkMimetypeGroupRule::class.java, id), "Mimetype group row still exists") },
        )
    }

    @Test
    fun `updating MapsId rules preserves their shared primary keys`() {
        val original = create<SymbolField>(symbol(SymbolValidationsDto(
            size = SizeRuleDto(min = 2, max = 20, message = "Original"),
            regex = RegexRuleDto(pattern = "^[a-z]+$"),
        )))
        val fieldId = assertNotNull(original.id)
        assertEquals(fieldId, assertNotNull(original.validations?.size).fieldId)
        assertEquals(fieldId, assertNotNull(original.validations?.regex).fieldId)

        val updated = update<SymbolField>(symbol(SymbolValidationsDto(
            size = SizeRuleDto(min = 3, max = 30, message = "Updated"),
            regex = RegexRuleDto(pattern = "^[A-Z]+$", message = "Uppercase only"),
        )))
        assertEquals(fieldId, updated.id)
        val size = assertNotNull(updated.validations?.size)
        assertEquals(fieldId, size.fieldId)
        assertEquals(3L, size.min)
        assertEquals(30L, size.max)
        assertEquals("Updated", size.message)
        assertEquals(30L, assertNotNull(entityManager.find(SizeRule::class.java, fieldId)).max)
        val regex = assertNotNull(updated.validations?.regex)
        assertEquals(fieldId, regex.fieldId)
        assertEquals("^[A-Z]+$", regex.pattern)
        assertEquals("Uppercase only", regex.message)
    }

    @Test
    fun `removing a MapsId rule deletes its row and allows it to be re-added`() {
        val original = create<SymbolField>(symbol(SymbolValidationsDto(
            size = SizeRuleDto(min = 2, max = 20),
            regex = RegexRuleDto(pattern = "^[a-z]+$"),
        )))
        val fieldId = assertNotNull(original.id)
        assertEquals(fieldId, assertNotNull(original.validations?.regex).fieldId)

        val updated = update<SymbolField>(symbol(SymbolValidationsDto(
            size = SizeRuleDto(min = 2, max = 20),
        )))
        assertEquals(fieldId, updated.id)
        assertEquals(fieldId, updated.validations?.size?.fieldId)
        assertAll(
            "Removing the regex must not leave the old rule in the database",
            { assertNull(updated.validations?.regex, "Regex still associated") },
            { assertNull(entityManager.find(RegexRule::class.java, fieldId), "Regex rule row still exists") },
        )

        // Re-add a rule after its row was deleted, while removing another.
        val recreated = update<SymbolField>(symbol(SymbolValidationsDto(
            regex = RegexRuleDto(pattern = "^[A-Z]+$", message = "Uppercase only"),
        )))
        assertEquals(fieldId, recreated.id)
        assertEquals(fieldId, assertNotNull(recreated.validations?.regex).fieldId)
        assertEquals("^[A-Z]+$", recreated.validations?.regex?.pattern)
        assertEquals("Uppercase only", recreated.validations?.regex?.message)
        assertNull(entityManager.find(SizeRule::class.java, fieldId))
    }

    @Test
    fun `rich text node restrictions can be added modified and removed independently`() {
        val original = create<RichTextField>(richText(null))
        val fieldId = assertNotNull(original.id)

        val withNodes = update<RichTextField>(richText(RichTextNodesRuleDto(
            embeddedEntryBlock = entryNode(2, "article", "review"),
            embeddedAssetBlock = assetNode(4),
            entryHyperlink = entryNode(3, "review"),
        )))
        assertEquals(fieldId, withNodes.id)
        val rule = assertNotNull(withNodes.validations?.nodes)
        assertEquals(fieldId, rule.fieldId)
        val initial = assertNotNull(rule.restrictions)
        val entryId = assertNotNull(initial.embeddedEntryBlock?.id)
        val assetId = assertNotNull(initial.embeddedAssetBlock?.id)
        val removedEntryId = assertNotNull(initial.entryHyperlink?.id)
        assertEquals(entryId, initial.embeddedEntryBlock?.linkContentType?.nodeId)
        assertEquals(removedEntryId, initial.entryHyperlink?.linkContentType?.nodeId)

        val updated = update<RichTextField>(richText(RichTextNodesRuleDto(
            embeddedEntryBlock = entryNode(5, "article", "game"),
            embeddedAssetBlock = assetNode(7),
            embeddedEntryInline = entryNode(1, "game"),
        )))
        val revised = assertNotNull(updated.validations?.nodes)
        assertEquals(fieldId, revised.fieldId)
        val restrictions = assertNotNull(revised.restrictions)
        val entry = assertNotNull(restrictions.embeddedEntryBlock)
        val asset = assertNotNull(restrictions.embeddedAssetBlock)
        assertEquals(entryId, entry.id)
        assertEquals(5L, entry.size?.max)
        val link = assertNotNull(entry.linkContentType)
        assertEquals(entryId, link.nodeId)
        assertEquals(setOf("article", "game"), link.contentTypeIds)
        assertEquals(assetId, asset.id)
        assertEquals(7L, asset.size.max)
        assertNotNull(restrictions.embeddedEntryInline?.id)
        assertNull(restrictions.entryHyperlink)
        assertNull(entityManager.find(RichTextEntryNodeRestriction::class.java, removedEntryId))
        assertNull(entityManager.find(RichTextNodeLinkContentTypeRule::class.java, removedEntryId))

        // Remove the nested MapsId rule without deleting its parent node.
        val withoutLink = update<RichTextField>(richText(RichTextNodesRuleDto(
            embeddedEntryBlock = RichTextEntryNodeRestrictionDto(size = SizeRuleDto(max = 6)),
            embeddedEntryInline = entryNode(1, "game"),
        )))
        val remaining = assertNotNull(withoutLink.validations?.nodes?.restrictions)
        assertEquals(entryId, remaining.embeddedEntryBlock?.id)
        assertEquals(6L, remaining.embeddedEntryBlock?.size?.max)
        assertNull(remaining.embeddedEntryBlock?.linkContentType)
        assertNull(entityManager.find(RichTextNodeLinkContentTypeRule::class.java, entryId))
        assertNull(entityManager.find(RichTextAssetNodeRestriction::class.java, assetId))
    }

    @Test
    fun `removing the rich text nodes rule cascades to its nested restrictions`() {
        val original = create<RichTextField>(richText(RichTextNodesRuleDto(
            embeddedEntryBlock = entryNode(2, "article"),
            assetHyperlink = assetNode(3),
        )))
        val fieldId = assertNotNull(original.id)
        val restrictions = assertNotNull(original.validations?.nodes?.restrictions)
        val entryId = assertNotNull(restrictions.embeddedEntryBlock?.id)
        val assetId = assertNotNull(restrictions.assetHyperlink?.id)

        // Keep a size validation so this specifically removes the nodes rule.
        val updated = update<RichTextField>(richText(null))
        assertEquals(fieldId, updated.id)
        assertNotNull(updated.validations?.size)
        assertAll(
            "The nodes rule and its nested entities must be removed",
            { assertNull(updated.validations?.nodes, "Nodes rule still associated") },
            { assertNull(entityManager.find(RichTextNodesRule::class.java, fieldId), "Nodes rule row still exists") },
            { assertNull(entityManager.find(RichTextEntryNodeRestriction::class.java, entryId), "Entry restriction row still exists") },
            { assertNull(entityManager.find(RichTextNodeLinkContentTypeRule::class.java, entryId), "Nested link rule row still exists") },
            { assertNull(entityManager.find(RichTextAssetNodeRestriction::class.java, assetId), "Asset restriction row still exists") },
        )
    }

    @Test
    fun `symbol array locale defaults preserve existing locale identity and remove omitted locales`() {
        val original = create<SymbolArrayField>(symbolArray(
            "en-US" to listOf("RPG", "Adventure"),
            "hr-HR" to listOf("Avantura"),
        ))
        val fieldId = assertNotNull(original.id)
        val englishId = assertNotNull(original.defaultValuesByLocale[en]?.id)
        val croatian = assertNotNull(original.defaultValuesByLocale[hr])
        val croatianId = assertNotNull(croatian.id)
        val removedValueIds = croatian.values.map { assertNotNull(it.id) }

        val updated = update<SymbolArrayField>(symbolArray(
            "en-US" to listOf("Strategy", "Adventure"),
            "de-DE" to listOf("Abenteuer"),
        ))
        assertEquals(fieldId, updated.id)
        assertEquals(setOf(en, de), updated.defaultValuesByLocale.keys)
        val english = assertNotNull(updated.defaultValuesByLocale[en])
        assertEquals(englishId, english.id)
        assertEquals(listOf("Strategy", "Adventure"), english.values.map { it.value })
        val german = assertNotNull(updated.defaultValuesByLocale[de])
        assertNotNull(german.id)
        assertEquals(fieldId, german.field.id)
        assertEquals(listOf("Abenteuer"), german.values.map { it.value })
        assertNull(entityManager.find(SymbolArrayLocaleDefaults::class.java, croatianId))
        removedValueIds.forEach { id ->
            assertNull(entityManager.find(SymbolArrayDefaultValue::class.java, id))
        }
    }

    @Test
    fun `ordered symbol array defaults grow reorder and shrink without replacing retained children`() {
        val original = create<SymbolArrayField>(symbolArray("en-US" to listOf("RPG", "Adventure")))
        val initial = assertNotNull(original.defaultValuesByLocale[en])
        val localeId = assertNotNull(initial.id)
        val initialIds = initial.values.map { assertNotNull(it.id) }

        val grown = update<SymbolArrayField>(symbolArray(
            "en-US" to listOf("Adventure", "RPG", "Adventure", "Strategy"),
        ))
        val grownDefaults = assertNotNull(grown.defaultValuesByLocale[en])
        assertEquals(localeId, grownDefaults.id)
        assertEquals(listOf("Adventure", "RPG", "Adventure", "Strategy"), grownDefaults.values.map { it.value })
        val grownIds = grownDefaults.values.map { assertNotNull(it.id) }
        assertEquals(initialIds, grownIds.take(2))
        assertEquals(4, grownIds.toSet().size)
        assertTrue(grownDefaults.values.all { it.localeDefaults.id == localeId })

        val shrunk = update<SymbolArrayField>(symbolArray("en-US" to listOf("Strategy")))
        val shrunkDefaults = assertNotNull(shrunk.defaultValuesByLocale[en])
        assertEquals(localeId, shrunkDefaults.id)
        assertEquals(listOf("Strategy"), shrunkDefaults.values.map { it.value })
        assertEquals(listOf(initialIds.first()), shrunkDefaults.values.map { it.id })
        grownIds.drop(1).forEach { id ->
            assertNull(entityManager.find(SymbolArrayDefaultValue::class.java, id))
        }

        val cleared = update<SymbolArrayField>(symbolArray())
        assertTrue(cleared.defaultValuesByLocale.isEmpty())
        assertNull(entityManager.find(SymbolArrayLocaleDefaults::class.java, localeId))
        assertNull(entityManager.find(SymbolArrayDefaultValue::class.java, initialIds.first()))
    }

    @Test
    fun `scalar defaults update existing locales and remove omitted values`() {
        val original = create<SymbolField>(SymbolFieldDto(
            id = "field", name = "Field", localized = true,
            defaultValues = StringDefaultValuesDto(mapOf("en-US" to "Original", "hr-HR" to "Staro")),
        ))
        val fieldId = assertNotNull(original.id)

        val updated = update<SymbolField>(SymbolFieldDto(
            id = "field", name = "Field", localized = true,
            defaultValues = StringDefaultValuesDto(mapOf("en-US" to "Updated", "de-DE" to "Neu")),
        ))
        assertEquals(fieldId, updated.id)
        assertEquals(mapOf(en to "Updated", de to "Neu"), updated.defaultValueByLocale)

        val cleared = update<SymbolField>(SymbolFieldDto(id = "field", name = "Field", localized = true))
        assertEquals(fieldId, cleared.id)
        assertTrue(cleared.defaultValueByLocale.isEmpty())
    }

    private fun asset(validations: AssetValidationsDto?) =
        AssetFieldDto(id = "field", name = "Field", validations = validations)

    private fun symbol(validations: SymbolValidationsDto?) =
        SymbolFieldDto(id = "field", name = "Field", validations = validations)

    private fun richText(nodes: RichTextNodesRuleDto?) =
        RichTextFieldDto(
            id = "field",
            name = "Field",
            validations = RichTextValidationsDto(size = SizeRuleDto(max = 1000), nodes = nodes),
        )

    private fun entryNode(max: Long, vararg contentTypes: String) =
        RichTextEntryNodeRestrictionDto(
            size = SizeRuleDto(max = max),
            linkContentType = LinkContentTypeRuleDto(contentTypeIds = contentTypes.toMutableSet()),
        )

    private fun assetNode(max: Long) =
        RichTextAssetNodeRestrictionDto(size = SizeRuleDto(max = max))

    private fun symbolArray(vararg defaults: Pair<String, List<String>>) =
        SymbolArrayFieldDto(
            id = "field",
            name = "Field",
            localized = true,
            defaultValues = defaults.takeIf { it.isNotEmpty() }?.let {
                StringArrayDefaultValuesDto(it.toMap())
            },
        )

    private fun contentType(field: FieldDto) = ContentTypeDto(
        id = contentTypeId,
        name = "Persistence test",
        fields = mutableListOf(field),
    )

    private inline fun <reified T : Field> create(field: FieldDto): T {
        service.create(contentType(field))
        return flushAndReload()
    }

    private inline fun <reified T : Field> update(field: FieldDto): T {
        service.update(contentTypeId, contentType(field))
        return flushAndReload()
    }

    // Always detach before asserting so these tests examine persisted state, not the mutated graph.
    private inline fun <reified T : Field> flushAndReload(): T {
        entityManager.flush()
        entityManager.clear()
        val contentType = assertNotNull(entityManager.find(ContentType::class.java, contentTypeId))
        return contentType.fields.single() as T
    }
}
