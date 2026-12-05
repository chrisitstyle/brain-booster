export type GameModeStorageKey =
  | "multiple-choice"
  | "written"
  | "matching"
  | "custom-test";

export function getGameStorageKey(
  setId: number | string,
  mode: GameModeStorageKey,
) {
  const key = `brain-booster:game:${setId}:${mode}`;

  return mode === "multiple-choice" ? `${key}:v2` : key;
}
