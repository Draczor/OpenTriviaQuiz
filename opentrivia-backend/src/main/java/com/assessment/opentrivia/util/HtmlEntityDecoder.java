package com.assessment.opentrivia.util;

import org.springframework.web.util.HtmlUtils;
import java.util.List;
import java.util.stream.Collectors;

public class HtmlEntityDecoder {

    public static String decodeHtmlEntities(String text) {
        if (text == null) return null;
        return HtmlUtils.htmlUnescape(text);
    }

    public static List<String> decodeHtmlEntities(List<String> texts) {
        if (texts == null) return null;
        return texts.stream()
                .map(HtmlEntityDecoder::decodeHtmlEntities)
                .collect(Collectors.toList());
    }
}