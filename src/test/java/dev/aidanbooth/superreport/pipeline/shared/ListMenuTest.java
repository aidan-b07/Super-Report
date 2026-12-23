package dev.aidanbooth.superreport.pipeline.shared;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListMenuTest {

    @Test
    void pageButtonsStopAtTheEnds() {
        assertEquals(1, ListMenu.pages(0));
        assertEquals(1, ListMenu.pages(45));
        assertEquals(2, ListMenu.pages(46));
        assertEquals(1, ListMenu.pageAfterClick(ListMenu.NEXT_PAGE, 0, 46));
        assertEquals(1, ListMenu.pageAfterClick(ListMenu.NEXT_PAGE, 1, 46));
        assertEquals(0, ListMenu.pageAfterClick(ListMenu.PREVIOUS_PAGE, 1, 46));
        assertEquals(0, ListMenu.pageAfterClick(ListMenu.PREVIOUS_PAGE, 0, 46));
    }

    @Test
    void findsTheClickedEntry() {
        assertEquals(3, ListMenu.entryAt(3, 0, 46));
        assertEquals(45, ListMenu.entryAt(0, 1, 46));
        // An empty slot, then the button row
        assertEquals(-1, ListMenu.entryAt(1, 1, 46));
        assertEquals(-1, ListMenu.entryAt(ListMenu.CLOSE, 0, 100));
    }
}
