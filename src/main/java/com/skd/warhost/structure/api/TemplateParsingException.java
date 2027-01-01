package com.skd.warhost.structure.api;

public class TemplateParsingException extends Exception {
    public TemplateParsingException() {
    }

    public TemplateParsingException(String message) {
        super(message);
    }

    public TemplateParsingException(Throwable cause) {
        super(cause);
    }

    public TemplateParsingException(String message, Throwable cause) {
        super(message, cause);
    }

    public static class TemplateRuleParsingException extends TemplateParsingException {
        public TemplateRuleParsingException(String message) {
            super(message);
        }

        public TemplateRuleParsingException(Throwable cause) {
            super(cause);
        }

        public TemplateRuleParsingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
