package com.example.level2048

data class PlantStage(
    val value: Int,
    val name: String,
    val badgeEmoji: String,
    val flavorText: String
)

object PlantCodex {
    val stages: List<PlantStage> = listOf(
        PlantStage(2, "晨光种子", "🌱", "静待破土的第一缕晨光"),
        PlantStage(4, "初露嫩芽", "🌿", "在暖阳下舒展第一片新叶"),
        PlantStage(8, "三叶草簇", "🍀", "微风拂过书桌旁的绿意"),
        PlantStage(16, "铃兰花苞", "🔔", "垂首积蓄着温柔的花期"),
        PlantStage(32, "白雏菊", "🌼", "简单纯粹的午后小确幸"),
        PlantStage(64, "向日葵", "🌻", "永远朝着暖光生长的热烈"),
        PlantStage(128, "山茶花", "🌺", "层叠绽放的克制与浪漫"),
        PlantStage(256, "早樱枝", "🌸", "如云似雪的春日拾光"),
        PlantStage(512, "银杏秋叶", "🍂", "岁月沉淀后的金黄与宁静"),
        PlantStage(1024, "琥珀松柏", "🌲", "风雪不改的坚韧与守望"),
        PlantStage(2048, "拾光生命树", "🌳", "所有微光汇聚而成的森海奇迹")
    )

    private val byValueMap: Map<Int, PlantStage> = stages.associateBy { it.value }

    fun getByValue(value: Int): PlantStage? = byValueMap[value]
}
