import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.XmlException
import nl.adaptivity.xmlutil.serialization.XML
import nl.adaptivity.xmlutil.serialization.XmlParsingException
import nl.adaptivity.xmlutil.serialization.XmlSerialException
import nl.adaptivity.xmlutil.serialization.XmlSerialName
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

/**
 * Issue: error messages should contain element path and attribute name.
 *
 * `inner: Inner`  → error includes "outer", "inner", but not "amount"
 * `inner: Inner?` → error drops all three
 */
class XmlutilNullablePathTest {

    @Serializable
    @XmlSerialName("inner")
    data class Inner(
        @SerialName("amount") val amount: Double,
    )

    @Serializable
    @XmlSerialName("outer")
    data class OuterRequired(
        val inner: Inner,
    )

    @Serializable
    @XmlSerialName("outer_n")
    data class OuterNullable(
        val inner: Inner? = null,
    )

    @Test
    fun nonNullablePropertyIncludesPathAndAttributeInError() {
        val xml = """
            <outer>
              <inner amount="abc"/>
            </outer>
        """.trimIndent()

        val e = assertFailsWith<XmlException> {
            XML.v1.decodeFromString<OuterRequired>(xml)
        }

        val msg = e.message!!
        assertContains(msg, "outer")
        assertContains(msg, "inner")
        assertContains(msg, "amount")
    }

    @Test
    fun nullablePropertyIncludesPathAndAttributeInError() {
        val xml = """
            <outer_n>
              <inner amount="abc"/>
            </outer_n>
        """.trimIndent()

        val e = assertFailsWith<XmlParsingException> {
            XML.v1.decodeFromString<OuterNullable>(xml)
        }

        val msg = e.message!!
        assertContains(msg, "outer_n")
        assertContains(msg, "inner")
        assertContains(msg, "amount")
    }
}
