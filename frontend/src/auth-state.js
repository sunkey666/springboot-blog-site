import { ref } from "vue";

export const authVersion = ref(0);

export function bumpAuthVersion() {
  authVersion.value += 1;
}
