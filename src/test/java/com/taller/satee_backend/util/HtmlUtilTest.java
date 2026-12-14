package com.taller.satee_backend.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HtmlUtilTest {

    @Test
    void escapaEtiquetasYComillas() {
        assertEquals("&lt;b&gt;Ana &amp; &quot;Luis&quot;&lt;/b&gt;", HtmlUtil.escapar("<b>Ana & \"Luis\"</b>"));
    }

    @Test
    void devuelveVacioConNull() {
        assertEquals("", HtmlUtil.escapar(null));
    }
}
