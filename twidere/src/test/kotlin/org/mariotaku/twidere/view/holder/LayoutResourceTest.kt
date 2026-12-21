package org.mariotaku.twidere.view.holder

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mariotaku.twidere.R

class LayoutResourceTest {
    @Test
    fun timelineAndListLayoutResourcesAreAccessible() {
        assertEquals(R.layout.list_item_status, StatusViewHolder.layoutResource)
        assertEquals(R.layout.card_item_gap, GapViewHolder.layoutResource)
        assertEquals(R.layout.list_item_load_indicator, LoadIndicatorViewHolder.layoutResource)
        assertEquals(R.layout.adapter_item_dashboard_account, AccountProfileImageViewHolder.layoutResource)
        assertEquals(R.layout.list_item_draft, DraftViewHolder.layoutResource)
        assertEquals(R.layout.list_item_draft_clickable, DraftViewHolder.layoutResourceClickable)
    }
}
