package com.capitec.statement.service;

public final class StatementExceptions {
    private StatementExceptions() { }

    public static class InvalidStatementException extends RuntimeException {
        public InvalidStatementException(String message) { super(message); }
    }

    public static class StatementTooLargeException extends RuntimeException {
        public StatementTooLargeException(String message) { super(message); }
    }

    public static class InvalidDownloadTokenException extends RuntimeException {
        public InvalidDownloadTokenException() { super("Download token is invalid"); }
    }

    public static class ExpiredDownloadTokenException extends RuntimeException {
        public ExpiredDownloadTokenException() { super("Download link has expired"); }
    }
}