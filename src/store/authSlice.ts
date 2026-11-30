import { createSlice, type PayloadAction } from '@reduxjs/toolkit';

export type Session = { accessToken: string; email: string; role: string; expiresAt: number };
const initialState: { session: Session | null } = { session: null };
const auth = createSlice({
  name: 'auth', initialState,
  reducers: {
    signedIn(state, action: PayloadAction<Session>) { state.session = action.payload; },
    signedOut(state) { state.session = null; },
  },
});
export const { signedIn, signedOut } = auth.actions;
export default auth.reducer;
