package uno.skkk.oasis.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisSessionAuthTest {
    @Test
    fun detectsAuthExpiryOnlyForAuthenticatedRequests() {
        assertTrue(isAuthExpiredResponse(200, -99, authenticated = true))
        assertTrue(isAuthExpiredResponse(401, 0, authenticated = true))
        assertFalse(isAuthExpiredResponse(401, 0, authenticated = false))
        assertFalse(isAuthExpiredResponse(200, -1, authenticated = true))
        assertFalse(isAuthExpiredResponse(500, 0, authenticated = true))
    }
}
