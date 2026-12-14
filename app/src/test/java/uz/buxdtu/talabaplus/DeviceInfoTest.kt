package uz.buxdtu.talabaplus

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceInfoTest {

    @Test
    fun manufacturer_isCapitalized() {
        assertEquals("Samsung", DeviceInfo.formatManufacturer("samsung"))
        assertEquals("Google", DeviceInfo.formatManufacturer("Google"))
    }

    @Test
    fun manufacturer_blankOrNull_returnsEmpty() {
        assertEquals("", DeviceInfo.formatManufacturer(null))
        assertEquals("", DeviceInfo.formatManufacturer("   "))
    }

    @Test
    fun model_withoutManufacturerPrefix_isUnchanged() {
        assertEquals("Pixel 7", DeviceInfo.formatModel("Google", "Pixel 7"))
    }

    @Test
    fun model_withManufacturerPrefix_isTrimmed() {
        assertEquals("Redmi Note 12", DeviceInfo.formatModel("Xiaomi", "xiaomi Redmi Note 12"))
    }

    @Test
    fun model_equalToManufacturer_isKept() {
        assertEquals("Vivo", DeviceInfo.formatModel("vivo", "Vivo"))
    }

    @Test
    fun model_nullValues_returnEmpty() {
        assertEquals("", DeviceInfo.formatModel(null, null))
    }
}
