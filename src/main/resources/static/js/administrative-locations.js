(() => {
  const province = document.getElementById('province');
  const ward = document.getElementById('ward');
  const status = document.getElementById('location-status');
  if (!province || !ward || !status) return;

  const selectedProvince = province.dataset.selected || '';
  const selectedWard = ward.dataset.selected || '';
  let requestNumber = 0;
  function option(select, value, label) {
    const item = document.createElement('option');
    item.value = value;
    item.textContent = label;
    select.append(item);
    return item;
  }
  function showError() {
    status.textContent = 'Không tải được danh sách địa điểm. Bạn vẫn có thể nhập khu vực hoặc tên đường.';
    status.hidden = false;
  }
  function restore(select, value) {
    if (value && !Array.from(select.options).some(item => item.value === value)) option(select, value, value);
    select.value = value;
  }
  async function loadWards(code, previousWard = '') {
    const currentRequest = ++requestNumber;
    ward.replaceChildren(new Option('Tất cả phường / xã', ''));
    ward.disabled = !code;
    if (!code) return;
    ward.disabled = true;
    try {
      const response = await fetch(`https://provinces.open-api.vn/api/v2/p/${encodeURIComponent(code)}?depth=2`);
      if (!response.ok) throw new Error('Không tải được phường xã');
      const data = await response.json();
      if (currentRequest !== requestNumber) return;
      for (const item of data.wards || []) option(ward, item.name, item.name);
      restore(ward, previousWard);
      ward.disabled = false;
    } catch (_) {
      if (currentRequest !== requestNumber) return;
      restore(ward, previousWard);
      ward.disabled = false;
      showError();
    }
  }
  province.addEventListener('change', () => {
    const selected = province.selectedOptions[0];
    loadWards(selected && selected.dataset.code);
  });
  // Keep existing filters visible and submittable if the external service is unavailable.
  restore(province, selectedProvince);
  restore(ward, selectedWard);
  (async () => {
    try {
      const response = await fetch('https://provinces.open-api.vn/api/v2/p/');
      if (!response.ok) throw new Error('Không tải được tỉnh thành');
      const data = await response.json();
      province.replaceChildren(new Option('Tất cả tỉnh / thành phố', ''));
      for (const item of data) option(province, item.name, item.name).dataset.code = item.code;
      restore(province, selectedProvince);
      if (selectedProvince) await loadWards(province.selectedOptions[0].dataset.code, selectedWard);
      else ward.disabled = true;
    } catch (_) {
      showError();
    }
  })();
})();
