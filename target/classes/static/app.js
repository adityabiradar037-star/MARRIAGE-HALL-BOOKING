const API = '/api/v1/hall-bookings';
const $ = id => document.getElementById(id);
const form = $('bookingForm');

function showMessage(message, type = 'success') {
  const el = $('message'); el.textContent = message; el.className = `alert alert-${type}`;
  window.scrollTo({top: 0, behavior: 'smooth'});
  setTimeout(() => el.classList.add('d-none'), 5000);
}
function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
}
async function request(url, options = {}) {
  const response = await fetch(url, {headers: {'Content-Type':'application/json'}, ...options});
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || `Request failed (${response.status})`);
  return data;
}
function renderRows(bookings) {
  const body = $('bookingRows');
  if (!bookings.length) { body.innerHTML = '<tr><td colspan="8" class="text-center text-muted">No bookings found</td></tr>'; return; }
  body.innerHTML = bookings.map(b => {
    const status = String(b.bookingStatus || '').toUpperCase();
    const badge = status === 'CONFIRMED' ? 'success' : status === 'PENDING' ? 'warning text-dark' : 'secondary';
    return `<tr><td>${b.bookingId}</td><td>${escapeHtml(b.customerName)}</td><td>${escapeHtml(b.hallName)}</td>
      <td>${escapeHtml(b.eventDate)}</td><td>${b.hallCapacity}</td><td>${Number(b.rentAmount).toFixed(2)}</td>
      <td><span class="badge bg-${badge}">${escapeHtml(status)}</span></td>
      <td class="text-nowrap"><button class="btn btn-sm btn-outline-primary me-1" onclick="editBooking(${b.bookingId})">Edit</button>
      <button class="btn btn-sm btn-outline-danger" onclick="cancelBooking(${b.bookingId})">Cancel</button></td></tr>`;
  }).join('');
}
async function loadBookings(url = API) {
  try { renderRows(await request(url)); } catch (e) { showMessage(e.message, 'danger'); }
}
function resetForm() {
  form.reset(); $('bookingId').value = ''; $('formTitle').textContent = 'Add Hall Booking'; $('saveButton').textContent = 'Save Booking';
  $('eventDate').min = new Date(Date.now() + 86400000).toISOString().slice(0,10);
}
form.addEventListener('submit', async event => {
  event.preventDefault();
  const id = $('bookingId').value;
  const payload = {
    customerName: $('customerName').value.trim(), hallName: $('hallName').value.trim(),
    eventDate: $('eventDate').value, hallCapacity: Number($('hallCapacity').value),
    rentAmount: Number($('rentAmount').value), bookingStatus: $('bookingStatus').value
  };
  if (!payload.customerName || !payload.hallName || !payload.eventDate || payload.hallCapacity <= 50 || payload.rentAmount <= 0) {
    showMessage('Enter valid details. Date must be future, capacity must be above 50, and rent must be above 0.', 'danger'); return;
  }
  try {
    await request(id ? `${API}/${id}` : API, {method: id ? 'PUT' : 'POST', body: JSON.stringify(payload)});
    showMessage(id ? 'Booking updated successfully.' : 'Booking added successfully.');
    resetForm(); loadBookings();
  } catch (e) { showMessage(e.message, 'danger'); }
});
window.editBooking = async id => {
  try {
    const b = await request(`${API}/${id}`);
    $('bookingId').value = b.bookingId; $('customerName').value = b.customerName; $('hallName').value = b.hallName;
    $('eventDate').value = b.eventDate; $('hallCapacity').value = b.hallCapacity; $('rentAmount').value = b.rentAmount;
    $('bookingStatus').value = b.bookingStatus; $('formTitle').textContent = `Edit Booking #${id}`; $('saveButton').textContent = 'Update Booking';
    window.scrollTo({top: 0, behavior: 'smooth'});
  } catch (e) { showMessage(e.message, 'danger'); }
};
window.cancelBooking = async id => {
  if (!confirm(`Delete booking #${id}?`)) return;
  try { await request(`${API}/${id}`, {method:'DELETE'}); showMessage('Booking deleted.'); loadBookings(); }
  catch (e) { showMessage(e.message, 'danger'); }
};
$('resetButton').addEventListener('click', resetForm);
$('showAllButton').addEventListener('click', () => loadBookings());
$('dateReport').addEventListener('click', () => {
  const start = $('startDate').value, end = $('endDate').value;
  if (!start || !end) return showMessage('Select both start and end dates.', 'danger');
  loadBookings(`${API}/reports/dates?start=${encodeURIComponent(start)}&end=${encodeURIComponent(end)}`);
});
$('capacityReport').addEventListener('click', () => {
  const value = Number($('minCapacity').value);
  if (value <= 50) return showMessage('Minimum capacity must be greater than 50.', 'danger');
  loadBookings(`${API}/reports/capacity?minCapacity=${value}`);
});
$('statusReport').addEventListener('click', () => loadBookings(`${API}/reports/status?status=${encodeURIComponent($('statusFilter').value)}`));
resetForm(); loadBookings();
