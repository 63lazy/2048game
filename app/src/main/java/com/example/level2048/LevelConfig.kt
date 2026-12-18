package com.example.level2048

enum class CellType {
    EMPTY, NORMAL, OBSTACLE, FROZEN
}

data class Cell(
    val type: CellType = CellType.EMPTY,
    val value: Int = 0
)

data class LevelConfig(
    val id: Int,
    val name: String,
    val subtitle: String,
    val targetValue: Int,
    val maxMoves: Int,
    val initialRandomCount: Int,
    val presetCells: Map<Pair<Int, Int>, Cell>
)

object LevelRepository {
    val levels: List<LevelConfig> = listOf(
        LevelConfig(
            id = 1,
            name = "初见晨光",
            subtitle = "热身 · 认识步数限制",
            targetValue = 64,
            maxMoves = 45,
            initialRandomCount = 2,
            presetCells = emptyMap()
        ),
        LevelConfig(
            id = 2,
            name = "步步为营",
            subtitle = "规划 · 减少无效滑动",
            targetValue = 128,
            maxMoves = 70,
            initialRandomCount = 2,
            presetCells = mapOf(
                (0 to 0) to Cell(CellType.NORMAL, 16),
                (0 to 1) to Cell(CellType.NORMAL, 8)
            )
        ),
        LevelConfig(
            id = 3,
            name = "鹅卵石径",
            subtitle = "机制 · 固定石块阻挡",
            targetValue = 128,
            maxMoves = 80,
            initialRandomCount = 2,
            presetCells = mapOf(
                (1 to 1) to Cell(CellType.OBSTACLE, 0),
                (0 to 0) to Cell(CellType.NORMAL, 16)
            )
        ),
        LevelConfig(
            id = 4,
            name = "双石夹道",
            subtitle = "策略 · 对角通道腾挪",
            targetValue = 256,
            maxMoves = 140,
            initialRandomCount = 1,
            presetCells = mapOf(
                (1 to 1) to Cell(CellType.OBSTACLE, 0),
                (2 to 1) to Cell(CellType.OBSTACLE, 0),
                (0 to 0) to Cell(CellType.NORMAL, 32),
                (3 to 3) to Cell(CellType.NORMAL, 32)
            )
        ),
        LevelConfig(
            id = 5,
            name = "破冰之时",
            subtitle = "解谜 · 同值撞击破冰",
            targetValue = 256,
            maxMoves = 145,
            initialRandomCount = 1,
            presetCells = mapOf(
                (1 to 1) to Cell(CellType.OBSTACLE, 0),
                (1 to 2) to Cell(CellType.FROZEN, 16),
                (2 to 1) to Cell(CellType.FROZEN, 16),
                (0 to 0) to Cell(CellType.NORMAL, 16),
                (0 to 2) to Cell(CellType.NORMAL, 16)
            )
        ),
        LevelConfig(
            id = 6,
            name = "暖阳终章",
            subtitle = "综合 · 终极闯关挑战",
            targetValue = 512,
            maxMoves = 220,
            initialRandomCount = 1,
            presetCells = mapOf(
                (0 to 3) to Cell(CellType.OBSTACLE, 0),
                (3 to 0) to Cell(CellType.OBSTACLE, 0),
                (1 to 2) to Cell(CellType.FROZEN, 32),
                (2 to 1) to Cell(CellType.FROZEN, 32),
                (0 to 2) to Cell(CellType.NORMAL, 32),
                (3 to 1) to Cell(CellType.NORMAL, 32)
            )
        ),
        LevelConfig(
            id = 7,
            name = "繁花初绽",
            subtitle = "连击 · 滚雪球破冰",
            targetValue = 512,
            maxMoves = 210,
            initialRandomCount = 1,
            presetCells = mapOf(
                (1 to 1) to Cell(CellType.OBSTACLE, 0),
                (2 to 2) to Cell(CellType.FROZEN, 64),
                (0 to 2) to Cell(CellType.NORMAL, 64),
                (2 to 0) to Cell(CellType.NORMAL, 32)
            )
        ),
        LevelConfig(
            id = 8,
            name = "琥珀冰封",
            subtitle = "进阶 · 连击破千挑战",
            targetValue = 1024,
            maxMoves = 280,
            initialRandomCount = 1,
            presetCells = mapOf(
                (0 to 3) to Cell(CellType.OBSTACLE, 0),
                (1 to 1) to Cell(CellType.FROZEN, 128),
                (2 to 2) to Cell(CellType.FROZEN, 128),
                (0 to 1) to Cell(CellType.NORMAL, 128),
                (1 to 0) to Cell(CellType.NORMAL, 64),
                (2 to 0) to Cell(CellType.NORMAL, 64)
            )
        ),
        LevelConfig(
            id = 9,
            name = "林间秘境",
            subtitle = "策略 · 侧翼护栏破局",
            targetValue = 1024,
            maxMoves = 270,
            initialRandomCount = 1,
            presetCells = mapOf(
                (0 to 3) to Cell(CellType.OBSTACLE, 0),
                (3 to 0) to Cell(CellType.OBSTACLE, 0),
                (1 to 2) to Cell(CellType.FROZEN, 256),
                (0 to 2) to Cell(CellType.NORMAL, 128),
                (1 to 1) to Cell(CellType.NORMAL, 128),
                (2 to 1) to Cell(CellType.NORMAL, 64)
            )
        ),
        LevelConfig(
            id = 10,
            name = "拾光森海",
            subtitle = "终章 · 冲刺 2048",
            targetValue = 2048,
            maxMoves = 340,
            initialRandomCount = 1,
            presetCells = mapOf(
                (1 to 1) to Cell(CellType.FROZEN, 256),
                (2 to 2) to Cell(CellType.FROZEN, 256),
                (0 to 0) to Cell(CellType.NORMAL, 512),
                (0 to 1) to Cell(CellType.NORMAL, 256),
                (3 to 1) to Cell(CellType.NORMAL, 128),
                (3 to 2) to Cell(CellType.NORMAL, 128)
            )
        )
    )

    fun getLevel(id: Int): LevelConfig {
        return levels.firstOrNull { it.id == id } ?: levels.first()
    }
}
