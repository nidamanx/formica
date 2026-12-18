// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.nidamanx.formica.sync

import io.github.nidamanx.formica.domain.model.MeasureUnit
import io.github.nidamanx.formica.domain.model.MovementType
import io.github.nidamanx.formica.domain.model.Origin
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileLimitsTest {

    private val product = ProductDto(
        id = "p1", name = "Latte", unit = MeasureUnit.LITER, bestPriceCents = 0, minStock = 0,
        shelfLifeDays = 0, notes = "n".repeat(10_000), createdAt = 1, modifiedAt = 1, modifiedBy = "d",
    )
    private val batch = BatchDto(
        id = "b1", productId = "p1", locationId = "l1", origin = Origin.PURCHASED,
        createdAt = 1, modifiedAt = 1, modifiedBy = "d",
    )
    private val file = ExportFile(
        appVersion = "1.0.1",
        exportedAt = 1,
        device = DeviceDto("d".repeat(64), "n".repeat(500)),
        products = listOf(product),
        batches = listOf(batch),
        movements = listOf(MovementDto("m1", "b1", -1_500, MovementType.CONSUMPTION, null, 1, "d")),
    )

    @Test
    fun `values at the limits are accepted, negative movements included`() {
        assertTrue(file.isWithinLimits())
        assertTrue(ExportFile(appVersion = "1", exportedAt = 1, device = DeviceDto("d", "n")).isWithinLimits())
    }

    @Test
    fun `a text over its limit is refused`() {
        assertFalse(file.copy(device = DeviceDto("d".repeat(65), "n")).isWithinLimits())
        assertFalse(file.copy(device = DeviceDto("d", "n".repeat(501))).isWithinLimits())
        assertFalse(file.copy(products = listOf(product.copy(notes = "n".repeat(10_001)))).isWithinLimits())
        assertFalse(file.copy(products = listOf(product.copy(barcode = "1".repeat(101)))).isWithinLimits())
        assertFalse(file.copy(batches = listOf(batch.copy(locationId = "l".repeat(65)))).isWithinLimits())
        val item = ShoppingItemDto(id = "i1", text = "t".repeat(501), createdAt = 1, modifiedAt = 1, modifiedBy = "d")
        assertFalse(file.copy(shoppingItems = listOf(item)).isWithinLimits())
    }

    @Test
    fun `a negative amount is refused`() {
        assertFalse(file.copy(products = listOf(product.copy(minStock = -1))).isWithinLimits())
        assertFalse(file.copy(products = listOf(product.copy(bestPriceCents = -1))).isWithinLimits())
        assertFalse(file.copy(products = listOf(product.copy(expiryWarningDays = -1))).isWithinLimits())
        val item = ShoppingItemDto(id = "i1", quantity = -1, createdAt = 1, modifiedAt = 1, modifiedBy = "d")
        assertFalse(file.copy(shoppingItems = listOf(item)).isWithinLimits())
    }
}
