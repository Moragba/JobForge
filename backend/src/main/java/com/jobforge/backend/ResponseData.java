package com.jobforge.backend;

import java.util.List;

public record ResponseData(
    String subject,
    String salutation,
    List<Section> sections,
    String closing,
    String signatureName
) {
    public record Section(String paragraph, List<Bullet> bullets) {}
    public record Bullet(String title, String text) {}
}