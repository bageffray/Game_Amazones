package project;

import org.testng.annotations.Test;
import project.board_management.Board;

import java.util.logging.Filter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.testng.Assert.assertTrue;

public class DebugTest {

    @Test
    public void testPrintDebug() {
        class LogFilter implements Filter {
            boolean seenArrowBitboard = false;
            boolean seenWhiteQueens = false;
            boolean seenBlackQueens = false;
            boolean seenAllPieces = false;

            @Override
            public boolean isLoggable(LogRecord record) {
                String msg = record.getMessage();
                if (msg.contains("Bitboard of the arrow")) {
                    seenArrowBitboard = true;
                }
                if (msg.contains("Bitboard of the white queens")) {
                    seenWhiteQueens = true;
                }
                if (msg.contains("Bitboard of the black queens")) {
                    seenBlackQueens = true;
                }
                if (msg.contains("Bitboard of ever piece")) {
                    seenAllPieces = true;
                }
                return true;
            }
        }

        // Création d'un plateau et d'un logger
        Board board = new Board(10); // Taille arbitraire pour le test
        Logger logger = ConfigureLogger.getLogger();
        Debug debug = new Debug(board, logger);
        LogFilter filter = new LogFilter();
        logger.setFilter(filter);

        try {
            debug.printDebug();
            assertTrue(filter.seenArrowBitboard, "Arrow bitboard should be logged.");
            assertTrue(filter.seenWhiteQueens, "White queens bitboard should be logged.");
            assertTrue(filter.seenBlackQueens, "Black queens bitboard should be logged.");
            assertTrue(filter.seenAllPieces, "All pieces bitboard should be logged.");
        } finally {
            logger.setFilter(null);
        }
    }
}
