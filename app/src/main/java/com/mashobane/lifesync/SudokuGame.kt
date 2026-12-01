package com.mashobane.lifesync

import android.content.Context
import kotlin.random.Random

internal enum class SudokuDifficulty(val label: String, val blankCells: Int) {
    Easy("Easy", 34),
    Medium("Medium", 43),
    Hard("Hard", 50)
}

internal data class SudokuPuzzle(val givens: List<Int>, val solution: List<Int>)

private const val SUDOKU_PREFERENCES = "lifesync_sudoku_progress"

internal fun loadSudokuDifficulty(context: Context): SudokuDifficulty {
    val stored = context.getSharedPreferences(SUDOKU_PREFERENCES, Context.MODE_PRIVATE)
        .getString("difficulty", SudokuDifficulty.Easy.name)
    return SudokuDifficulty.entries.firstOrNull { it.name == stored } ?: SudokuDifficulty.Easy
}

internal fun saveSudokuDifficulty(context: Context, difficulty: SudokuDifficulty) {
    context.getSharedPreferences(SUDOKU_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putString("difficulty", difficulty.name).apply()
}

internal fun loadSudokuLevel(context: Context, difficulty: SudokuDifficulty): Int =
    context.getSharedPreferences(SUDOKU_PREFERENCES, Context.MODE_PRIVATE)
        .getInt("level_${difficulty.name}", 1).coerceAtLeast(1)

internal fun saveSudokuLevel(context: Context, difficulty: SudokuDifficulty, level: Int) {
    context.getSharedPreferences(SUDOKU_PREFERENCES, Context.MODE_PRIVATE)
        .edit().putInt("level_${difficulty.name}", level.coerceAtLeast(1)).apply()
}

internal fun generateSudoku(difficulty: SudokuDifficulty, level: Int): SudokuPuzzle {
    val random = Random(level * 31_337 + difficulty.ordinal * 7_919)
    val rowOrder = (0..2).shuffled(random).flatMap { band ->
        (0..2).shuffled(random).map { band * 3 + it }
    }
    val columnOrder = (0..2).shuffled(random).flatMap { stack ->
        (0..2).shuffled(random).map { stack * 3 + it }
    }
    val digitOrder = (1..9).shuffled(random)
    val transpose = random.nextBoolean()
    val solution = MutableList(81) { index ->
        var row = rowOrder[index / 9]
        var column = columnOrder[index % 9]
        if (transpose) row = column.also { column = row }
        digitOrder[(row * 3 + row / 3 + column) % 9]
    }
    val puzzle = solution.toMutableList()
    val removalOrder = (0 until 81).shuffled(random)
    var removed = 0
    for (index in removalOrder) {
        if (removed >= difficulty.blankCells) break
        val original = puzzle[index]
        puzzle[index] = 0
        if (countSolutions(puzzle, limit = 2) == 1) removed++ else puzzle[index] = original
    }
    return SudokuPuzzle(puzzle.toList(), solution.toList())
}

private fun countSolutions(board: MutableList<Int>, limit: Int): Int {
    var bestIndex = -1
    var bestCandidates: List<Int>? = null
    for (index in board.indices) {
        if (board[index] != 0) continue
        val candidates = candidatesAt(board, index)
        if (candidates.isEmpty()) return 0
        if (bestCandidates == null || candidates.size < bestCandidates.size) {
            bestIndex = index
            bestCandidates = candidates
            if (candidates.size == 1) break
        }
    }
    if (bestIndex < 0) return 1
    var solutions = 0
    for (candidate in bestCandidates.orEmpty()) {
        board[bestIndex] = candidate
        solutions += countSolutions(board, limit - solutions)
        board[bestIndex] = 0
        if (solutions >= limit) return solutions
    }
    return solutions
}

private fun candidatesAt(board: List<Int>, index: Int): List<Int> {
    val row = index / 9
    val column = index % 9
    val used = BooleanArray(10)
    for (offset in 0..8) {
        used[board[row * 9 + offset]] = true
        used[board[offset * 9 + column]] = true
    }
    val startRow = row / 3 * 3
    val startColumn = column / 3 * 3
    for (r in startRow until startRow + 3) {
        for (c in startColumn until startColumn + 3) used[board[r * 9 + c]] = true
    }
    return (1..9).filterNot { used[it] }
}
