import { create } from "zustand";

type AuthState = {
  accessToken: string | null;
  refreshToken: string | null;
  role: string | null;
  email: string | null;
  setSession: (accessToken: string, refreshToken: string, role: string, email: string) => void;
  clearSession: () => void;
};

const saved = sessionStorage;
export const useAuthStore = create<AuthState>((set) => ({
  accessToken: saved.getItem("foodoraAccess"),
  refreshToken: saved.getItem("foodoraRefresh"),
  role: saved.getItem("foodoraRole"),
  email: saved.getItem("foodoraEmail"),
  setSession: (accessToken, refreshToken, role, email) => {
    saved.setItem("foodoraAccess", accessToken);
    saved.setItem("foodoraRefresh", refreshToken);
    saved.setItem("foodoraRole", role);
    saved.setItem("foodoraEmail", email);
    set({ accessToken, refreshToken, role, email });
  },
  clearSession: () => {
    saved.removeItem("foodoraAccess");
    saved.removeItem("foodoraRefresh");
    saved.removeItem("foodoraRole");
    saved.removeItem("foodoraEmail");
    set({ accessToken: null, refreshToken: null, role: null, email: null });
  }
}));
