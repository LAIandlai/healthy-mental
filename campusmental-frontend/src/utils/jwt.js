export function parseJwt(token) {
    try {
        const payload = token.split('.')[1];
        if (!payload) {
            return null;
        }
        const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
        const decoded = decodeURIComponent(atob(base64)
            .split('')
            .map((char) => `%${`00${char.charCodeAt(0).toString(16)}`.slice(-2)}`)
            .join(''));
        return JSON.parse(decoded);
    }
    catch (error) {
        console.error('JWT parse failed', error);
        return null;
    }
}
//# sourceMappingURL=jwt.js.map