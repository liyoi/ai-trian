import { defineStore } from "pinia";

export interface User {
    id: string;
    name: string;
    email?: string;
    avatar_url?: string;
    provider?: string;
    roles?: string[];
}

export const useUserStore = defineStore("user", {
    state: () => ({
        user: null as User | null,
    }),

    actions: {
        setUser(user: User) {
            this.user = user;
        },
        clearUser() {
            this.user = null;
        },
    },

    getters: {
        isLoggedIn: (state) => !!state.user?.id,
        isAdmin: (state) => state.user?.roles?.includes("admin") ?? false,
    },
});
