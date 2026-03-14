import { defineStore } from 'pinia';

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    profile: null
  }),
  actions: {
    setToken(t) {
      this.token = t;
      localStorage.setItem('token', t || '');
    },
    setProfile(p) {
      this.profile = p;
    },
    logout() {
      this.setToken('');
      this.profile = null;
    }
  }
});
