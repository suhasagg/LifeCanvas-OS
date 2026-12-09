package com.lifecanvas.os;
import org.junit.Test;
import static org.junit.Assert.*;

public class OriginPolicyTest {
    @Test public void productionRequiresHttps() {
        assertEquals("https://example.org/",OriginPolicy.server("https://Example.ORG",false));
        assertNull(OriginPolicy.server("http://example.org",false));
        assertNull(OriginPolicy.server("http://10.0.2.2:8000",false));
    }
    @Test public void debugOnlyAllowsLocalHttp() {
        assertEquals("http://10.0.2.2:8000/",OriginPolicy.server("http://10.0.2.2:8000",true));
        assertNull(OriginPolicy.server("http://example.org",true));
    }
    @Test public void rejectsUntrustedAddressForms() {
        for (String u : new String[]{"javascript:alert(1)","file:///etc/passwd","https://a@b.com",
                "https://example.org/path","https://example.org/?x=1","https://example.org/#foo","https://example.org:99999"})
            assertNull(u,OriginPolicy.server(u,true));
    }
    @Test public void matchesOriginNotPrefix() {
        assertTrue(OriginPolicy.same("https://example.org/","https://EXAMPLE.ORG:443/api/me"));
        assertFalse(OriginPolicy.same("https://example.org/","https://example.org.evil.test/"));
        assertFalse(OriginPolicy.same("https://example.org/","http://example.org/"));
        assertFalse(OriginPolicy.same("https://example.org/","https://example.org:444/"));
    }
}
