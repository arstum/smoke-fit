package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "name") val name: String = "新配方",
    @ColumnInfo(name = "target_volume_ml") val targetVolumeMl: Double = 60.0,
    @ColumnInfo(name = "nicotine_base_mg") val nicotineBaseMg: Double = 48.0,
    @ColumnInfo(name = "target_nicotine_mg") val targetNicotineMg: Double = 3.0,
    @ColumnInfo(name = "pg_share") val pgShare: Double = 50.0,
    @ColumnInfo(name = "vg_share") val vgShare: Double = 50.0,
    @ColumnInfo(name = "water_pct") val waterPct: Double = 0.0,
    @ColumnInfo(name = "steep_days") val steepDays: Int = 7,
    @ColumnInfo(name = "rating") val rating: Int = 0,
    @ColumnInfo(name = "notes") val notes: String = "",
    @ColumnInfo(name = "image", typeAffinity = ColumnInfo.BLOB) val imageBytes: ByteArray? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RecipeEntity) return false
        return id == other.id &&
            name == other.name &&
            targetVolumeMl == other.targetVolumeMl &&
            nicotineBaseMg == other.nicotineBaseMg &&
            targetNicotineMg == other.targetNicotineMg &&
            pgShare == other.pgShare &&
            vgShare == other.vgShare &&
            waterPct == other.waterPct &&
            steepDays == other.steepDays &&
            rating == other.rating &&
            notes == other.notes &&
            updatedAt == other.updatedAt &&
            imageBytes.contentEquals(other.imageBytes)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + targetVolumeMl.hashCode()
        result = 31 * result + nicotineBaseMg.hashCode()
        result = 31 * result + targetNicotineMg.hashCode()
        result = 31 * result + pgShare.hashCode()
        result = 31 * result + vgShare.hashCode()
        result = 31 * result + waterPct.hashCode()
        result = 31 * result + steepDays
        result = 31 * result + rating
        result = 31 * result + notes.hashCode()
        result = 31 * result + updatedAt.hashCode()
        result = 31 * result + (imageBytes?.contentHashCode() ?: 0)
        return result
    }
}

@Entity(
    tableName = "recipe_flavors",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["recipe_id"])]
)
data class RecipeFlavorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "recipe_id") val recipeId: Long,
    @ColumnInfo(name = "flavor_name") val flavorName: String,
    @ColumnInfo(name = "percentage") val percentage: Double
)

data class RecipeWithFlavors(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recipe_id"
    )
    val flavors: List<RecipeFlavorEntity>
)
