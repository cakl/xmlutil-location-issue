import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.XmlException
import nl.adaptivity.xmlutil.serialization.XML
import nl.adaptivity.xmlutil.serialization.XmlParsingException
import nl.adaptivity.xmlutil.serialization.XmlSerialException
import nl.adaptivity.xmlutil.serialization.XmlSerialName
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/**
 * Bug: error locations report wrong line/column for attributes,
 * especially in multi-line XML.
 */
class XmlutilLocationInfoTest {

    @Serializable
    @XmlSerialName("item")
    data class Item(
        @SerialName("long_description") val longDescription: String? = null,
        @SerialName("price") val price: Double? = null,
    )

    @Test
    fun locationColumnDrift() {
        val xml = """<item long_description="x" price="abc"/>"""

        val e = assertFailsWith<XmlParsingException> {
            XML.v1.decodeFromString<Item>(xml)
        }

        val loc = e.extLocationInfo
        assertEquals("1:1", loc.toString(), "Location should be 1:1, error: ${e.message}")
    }

    @Serializable
    @XmlSerialName("item2")
    data class Item2(
        @SerialName("description") val description: String? = null,
        @SerialName("quantity") val quantity: Int? = null,
        @SerialName("price") val price: Double? = null,
        @SerialName("note") val note: String? = null,
    )

    @Serializable
    @XmlSerialName("root")
    data class Root(
        val item2: Item2,
    )

    @Test
    fun multiLineLocationReportsCorrectLine() {
        val xml = """
            <root>
              <item2 description="ok"
                quantity="1"
                price="abc"
                note="test"/>
            </root>
        """.trimIndent()

        val e = assertFailsWith<XmlException> {
            XML.v1.decodeFromString<Root>(xml)
        }

        val loc = e.locationInfo
        assertNotNull(loc, "locationInfo should not be null")
        assertEquals("2:3", loc.toString(), "Error should reference line 2 where <item2> starts, but was: $loc")
    }

    // <root><item2 description="ok" quantity="1" price="abc" note="test"/></root>
    //       ^ col 7: start of <item2
    @Test
    fun singleLineLocationReportsElementStart() {
        val xml = """<root><item2 description="ok" quantity="1" price="abc" note="test"/></root>"""

        val e = assertFailsWith<XmlException> {
            XML.v1.decodeFromString<Root>(xml)
        }

        val loc = e.locationInfo
        assertNotNull(loc, "locationInfo should not be null")
        assertEquals("1:7", loc.toString(), "Error should reference col 7 (start of <item2>), but was: $loc")
    }
}