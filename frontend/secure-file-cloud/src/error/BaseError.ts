export class BaseError extends Error {
    private readonly code: string;

    constructor(code: string, message: string) {
        super(message);
        this.code = code;
    }

    getCode(): string {
        return this.code;  
    }
}