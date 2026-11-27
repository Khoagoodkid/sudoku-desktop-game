package sudoku.view;

import sudoku.model.models.SudokuBoard;
import sudoku.model.solver.BacktrackingSudokuSolver;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DifficultyTest {

    @Test 
    void testDifficultyClearsCorrectNumberOfFields_easy() throws Exception {
        int expectedEmptyFields = 30;
        DifficultyEnum difficulty = DifficultyEnum.EASY;

        SudokuBoard board =
                new SudokuBoard(new BacktrackingSudokuSolver());

        board.solveGame();

        difficulty.clearSudokuFieldsFromSudokuBoardBasedOnDifficulty(board);

        int emptyFields = 0;

        for (int y = 0; y < SudokuBoard.BOARD_SIZE; y++) {
            for (int x = 0; x < SudokuBoard.BOARD_SIZE; x++) {
                if (board.getField(x, y).getValue() == 0) {
                    emptyFields++;
                }
            }
        }

        assertEquals(expectedEmptyFields, emptyFields);
    }
}