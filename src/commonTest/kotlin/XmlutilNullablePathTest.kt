import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.XmlException
import nl.adaptivity.xmlutil.serialization.XML
import nl.adaptivity.xmlutil.serialization.XmlSerialException
import nl.adaptivity.xmlutil.serialization.XmlSerialName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Issue #353 — errContext should contain the full element/attribute path.
 *
 * Fix shipped in dev commit 62e62b636 (2026-04-18) introduces `errContext` on
 * XmlException / XmlSerialException. These tests assert the DESIRED full path
 * "<root>/<child>/<attribute>" and record the CURRENTLY observed value in a
 * comment so the gap is explicit.
 */
class XmlutilNullablePathTest {

    @Serializable
    @XmlSerialName("inner")
    data class Inner(
        @SerialName("amount") val amount: Double,
    )

    @Serializable
    @XmlSerialName("outer")
    data class OuterRequired(val inner: Inner)

    @Serializable
    @XmlSerialName("outer_n")
    data class OuterNullable(val inner: Inner? = null)

    @Test
    fun nonNullablePropertyErrContextContainsFullPath() {
        val xml = """
            <outer>
              <inner amount="abc"/>
            </outer>
        """.trimIndent()

        // Non-nullable case is thrown as XmlException (wraps XmlParsingException).
        val e = assertFailsWith<XmlException> {
            XML.v1.decodeFromString<OuterRequired>(xml)
        }

        // Currently observed: errContext = null  (XmlException.addErrorContext
        // computes the new value but never assigns it — see XmlException.kt:46-51).
        assertEquals("outer/inner/amount", e.errContext)
    }

    @Test
    fun nullablePropertyErrContextContainsFullPath() {
        val xml = """
            <outer_n>
              <inner amount="abc"/>
            </outer_n>
        """.trimIndent()

        val e = assertFailsWith<XmlSerialException> {
            XML.v1.decodeFromString<OuterNullable>(xml)
        }

        // Currently observed: errContext = "outer_n/amount"  (the intermediate
        // "inner" element is missing from the path for nullable wrappers).
        assertEquals("outer_n/inner/amount", e.errContext)
    }
}
