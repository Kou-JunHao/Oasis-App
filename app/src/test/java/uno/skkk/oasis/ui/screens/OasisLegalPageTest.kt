package uno.skkk.oasis.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class OasisLegalPageTest {
    @Test
    fun privacyAndAgreementUseInAppOfficialPages() {
        assertEquals("隐私协议", OasisLegalPage.Privacy.title)
        assertEquals(
            "https://cloud.hnkzy.com/h5/#/pages/app/clause",
            OasisLegalPage.Privacy.url,
        )
        assertEquals("用户协议", OasisLegalPage.Agreement.title)
        assertEquals(
            "https://cloud.hnkzy.com/h5/#/pages/app/agreement",
            OasisLegalPage.Agreement.url,
        )
    }
}
