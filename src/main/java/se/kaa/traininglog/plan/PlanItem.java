package se.kaa.traininglog.plan;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import se.kaa.traininglog.logic.Text;

import java.util.regex.Pattern;

/**
 * One exercise in a day's plan. Field names follow plan.json, which is copied from the page:
 * n = name, key = regex that finds it in history, log = name as logged with the target weight,
 * t = target chip text, why = the reasoning shown under the card.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanItem(
        @JsonProperty("n") String name,
        @JsonProperty("key") String keyRegex,
        @JsonProperty("log") String log,
        @JsonProperty("t") String target,
        @JsonProperty("sets") String sets,
        @JsonProperty("reps") String reps,
        @JsonProperty("why") String why,
        @JsonIgnore Long customId) {

    public static PlanItem custom(Long id, String name, String kg, String sets, String reps) {
        return new PlanItem(name, "^" + Pattern.quote(name), Text.loggedName(name, kg, false), "",
                Text.orEmpty(sets), Text.orEmpty(reps), "Added by you.", id);
    }

    @JsonIgnore
    public boolean isCustom() {
        return customId != null;
    }

    /** Key used for today's checklist row. */
    @JsonIgnore
    public String checklistKey() {
        return isCustom() ? "c-" + customId : Text.slug(name);
    }

    @JsonIgnore
    public Pattern historyPattern() {
        return Pattern.compile(keyRegex, Pattern.CASE_INSENSITIVE);
    }

    @JsonIgnore
    public Text.Weight defaultWeight() {
        return Text.weightIn(log);
    }

    /** Logged name without the weight, e.g. "Leg press". */
    @JsonIgnore
    public String baseName() {
        return Text.withoutTrailingParen(log);
    }
}
