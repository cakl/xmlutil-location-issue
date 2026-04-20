import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.serialization.XML
import nl.adaptivity.xmlutil.serialization.XmlSerialException
import nl.adaptivity.xmlutil.serialization.XmlSerialName
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/**
 * Bug: on iOS, xmlutil reports "<unknown>" instead of the actual failing value.
 *
 * Given `<item amount="abc"/>` where `amount` is a Double:
 * - JVM: error includes `For input string: "abc"`
 * - iOS: error includes `<unknown>` because Kotlin/Native's
 *        NumberFormatException does not carry the input string
 */
class XmlutilIosErrorMessageTest {

    @Serializable
    @XmlSerialName("item")
    data class Item(
        @SerialName("amount") val amount: Double,
    )

    @Test
    fun errorMessageDoesNotContainUnknown() {
        val xml = """<item amount="abc"/>"""

        val e = assertFailsWith<XmlSerialException> {
            XML.v1.decodeFromString<Item>(xml)
        }

        assertFalse(
            "<unknown>" in e.message!!,
            "Error message should not contain '<unknown>', but got: ${e.message}",
        )
    }
}
