package fr.gosim.bot.api.feature.document.application.core.dto;

public record ScrapabilityCheckResponse(boolean scrapable, String reason) {

    public static ScrapabilityCheckResponse ok() {
        return new ScrapabilityCheckResponse(true, "Le site est accessible et peut être scrappé");
    }

    public static ScrapabilityCheckResponse fail(String reason) {
        return new ScrapabilityCheckResponse(false, reason);
    }
}
