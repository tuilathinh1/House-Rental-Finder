// A synchronous guard prevents two submissions from starting before React rerenders.
export function createSubmissionGate() {
  let active = false;
  return async function run(task) {
    if (active) return false;
    active = true;
    try {
      await task();
      return true;
    } finally {
      active = false;
    }
  };
}
