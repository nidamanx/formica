// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.nidamanx.formica.sync

/*
 * Limits for a file received from another app (SPEC §11.3). They are far beyond real use:
 * a file outside them was not written by Formica as it is, and is refused as a whole.
 * Movements are not checked for sign: a consumption is negative by nature.
 */

/** A pantry with years of movements stays under 1 MB. */
const val MAX_FILE_BYTES = 20L * 1024 * 1024

private const val MAX_ID = 64
private const val MAX_NAME = 500
private const val MAX_SHORT_TEXT = 100
private const val MAX_NOTES = 10_000

/** True if every value of [this] is within the limits above. */
fun ExportFile.isWithinLimits(): Boolean {
    val ids = sequence {
        yield(device.id)
        locations.forEach { yield(it.id); yield(it.modifiedBy); yield(it.mergedIntoId) }
        categories.forEach { yield(it.id); yield(it.modifiedBy); yield(it.mergedIntoId) }
        stores.forEach { yield(it.id); yield(it.modifiedBy); yield(it.mergedIntoId) }
        products.forEach {
            yield(it.id); yield(it.modifiedBy); yield(it.mergedIntoId)
            yield(it.categoryId); yield(it.defaultLocationId); yield(it.bestPriceStoreId)
        }
        batches.forEach {
            yield(it.id); yield(it.modifiedBy); yield(it.productId); yield(it.locationId); yield(it.storeId)
        }
        movements.forEach { yield(it.id); yield(it.batchId); yield(it.groupId); yield(it.deviceId) }
        shoppingItems.forEach {
            yield(it.id); yield(it.modifiedBy); yield(it.productId); yield(it.storeId); yield(it.categoryId)
        }
    }
    val names = sequence {
        yield(device.name)
        locations.forEach { yield(it.name) }
        categories.forEach { yield(it.name) }
        stores.forEach { yield(it.name) }
        products.forEach { yield(it.name) }
        shoppingItems.forEach { yield(it.text) }
    }
    val shortTexts = sequence {
        yield(appVersion)
        locations.forEach { yield(it.icon) }
        categories.forEach { yield(it.icon) }
        products.forEach { yield(it.barcode); yield(it.bestPriceReference) }
    }
    val notes = sequence {
        locations.forEach { yield(it.notes) }
        stores.forEach { yield(it.notes) }
        products.forEach { yield(it.notes) }
        batches.forEach { yield(it.notes) }
        shoppingItems.forEach { yield(it.notes) }
    }
    val counts = sequence {
        products.forEach {
            yield(it.bestPriceCents); yield(it.minStock)
            yield(it.shelfLifeDays?.toLong()); yield(it.daysAfterOpening?.toLong())
            yield(it.daysUntilReady?.toLong()); yield(it.expiryWarningDays?.toLong())
        }
        shoppingItems.forEach { yield(it.quantity) }
    }
    return ids.fits(MAX_ID) && names.fits(MAX_NAME) && shortTexts.fits(MAX_SHORT_TEXT) &&
        notes.fits(MAX_NOTES) && counts.all { it == null || it >= 0 }
}

private fun Sequence<String?>.fits(max: Int) = all { it == null || it.length <= max }
