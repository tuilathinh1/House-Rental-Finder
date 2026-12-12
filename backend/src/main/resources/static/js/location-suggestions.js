(() => {
  const input = document.querySelector('input[name="district"]');
  const list = document.getElementById('location-suggestions');
  if (!input || !list) return;

  let timer;
  let pending;
  input.addEventListener('input', () => {
    clearTimeout(timer);
    if (pending) pending.abort();
    list.replaceChildren();
    const query = input.value.trim();
    if (query.length < 3) return;
    timer = setTimeout(async () => {
      const controller = new AbortController();
      pending = controller;
      try {
        const url = new URL('https://photon.komoot.io/api/');
        url.search = new URLSearchParams({ q: query, limit: '10', bbox: '102.1,8.1,109.6,23.4' });
        const response = await fetch(url, { signal: controller.signal });
        if (!response.ok) return;
        const result = await response.json();
        if (input.value.trim() !== query) return;
        const seen = new Set();
        for (const feature of result.features || []) {
          const place = feature.properties || {};
          const name = place.name;
          if (place.countrycode !== 'VN' || !name || name.length > 120 || seen.has(name)) continue;
          seen.add(name);
          const option = document.createElement('option');
          option.value = name;
          option.label = [place.district, place.city, place.state].filter(Boolean).join(', ');
          list.append(option);
        }
      } catch (error) {
        if (error.name !== 'AbortError') list.replaceChildren();
      }
    }, 1000);
  });
})();
