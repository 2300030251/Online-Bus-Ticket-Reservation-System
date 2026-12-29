import { useState, useEffect } from 'react';
import api, { extractErrorMessage } from '../services/api';

export default function ProfilePage() {
  const [profile, setProfile] = useState({ fullName: '', phone: '', gender: 'MALE', dateOfBirth: '', address: '', city: '', state: '' });
  const [passengers, setPassengers] = useState([]);
  const [newPass, setNewPass] = useState({ fullName: '', age: 25, gender: 'MALE', idProofType: 'AADHAAR', idProofNumber: '' });
  const [pwd, setPwd] = useState({ currentPassword: '', newPassword: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadData = () => {
    api.get('/users/me').then(({ data }) => {
      setProfile({
        fullName: data.fullName || '',
        phone: data.phone || '',
        gender: data.gender || 'MALE',
        dateOfBirth: data.dateOfBirth || '',
        address: data.address || '',
        city: data.city || '',
        state: data.state || ''
      });
    }).catch((e) => setErr(extractErrorMessage(e)));

    api.get('/users/me/passengers')
      .then(({ data }) => setPassengers(Array.isArray(data) ? data : []))
      .catch(() => {});
  };

  useEffect(() => { loadData(); }, []);

  const saveProfile = async (e) => {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await api.put('/users/me', { ...profile, dateOfBirth: profile.dateOfBirth || null });
      setMsg('Profile updated successfully.');
    } catch (e2) {
      setErr(extractErrorMessage(e2));
    }
  };

  const addPassenger = async (e) => {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await api.post('/users/me/passengers', { ...newPass, age: Number(newPass.age) });
      setNewPass({ fullName: '', age: 25, gender: 'MALE', idProofType: 'AADHAAR', idProofNumber: '' });
      loadData();
      setMsg('Saved passenger added.');
    } catch (e2) {
      setErr(extractErrorMessage(e2));
    }
  };

  const deletePassenger = async (id) => {
    await api.delete(`/users/me/passengers/${id}`);
    loadData();
  };

  const changePassword = async (e) => {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await api.post('/auth/change-password', pwd);
      setPwd({ currentPassword: '', newPassword: '' });
      setMsg('Password changed successfully.');
    } catch (e2) {
      setErr(extractErrorMessage(e2));
    }
  };

  return (
    <div className="container py-4">
      <h3 className="fw-bold mb-4">Profile & Saved Passengers</h3>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="row g-4">
        <div className="col-lg-6">
          <form className="bc-card p-4 mb-4" onSubmit={saveProfile}>
            <h5 className="fw-bold mb-3">Personal Information</h5>
            <div className="row g-2">
              <div className="col-12">
                <label className="form-label small fw-semibold">Full Name</label>
                <input className="form-control" value={profile.fullName} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Phone</label>
                <input className="form-control" value={profile.phone} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Gender</label>
                <select className="form-select" value={profile.gender} onChange={(e) => setProfile({ ...profile, gender: e.target.value })}>
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">City</label>
                <input className="form-control" value={profile.city} onChange={(e) => setProfile({ ...profile, city: e.target.value })} />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">State</label>
                <input className="form-control" value={profile.state} onChange={(e) => setProfile({ ...profile, state: e.target.value })} />
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Address</label>
                <input className="form-control" value={profile.address} onChange={(e) => setProfile({ ...profile, address: e.target.value })} />
              </div>
            </div>
            <button className="btn btn-bc-primary mt-3">Save Profile</button>
          </form>

          <form className="bc-card p-4" onSubmit={changePassword}>
            <h5 className="fw-bold mb-3">Change Password</h5>
            <div className="mb-2">
              <label className="form-label small fw-semibold">Current Password</label>
              <input type="password" className="form-control" value={pwd.currentPassword} onChange={(e) => setPwd({ ...pwd, currentPassword: e.target.value })} required />
            </div>
            <div className="mb-3">
              <label className="form-label small fw-semibold">New Password</label>
              <input type="password" className="form-control" minLength={6} value={pwd.newPassword} onChange={(e) => setPwd({ ...pwd, newPassword: e.target.value })} required />
            </div>
            <button className="btn btn-dark">Update Password</button>
          </form>
        </div>

        <div className="col-lg-6">
          <div className="bc-card p-4">
            <h5 className="fw-bold mb-3">Saved Co-Passengers</h5>
            <form className="row g-2 mb-4 pb-3 border-bottom" onSubmit={addPassenger}>
              <div className="col-12">
                <input className="form-control form-control-sm" placeholder="Passenger full name" required value={newPass.fullName} onChange={(e) => setNewPass({ ...newPass, fullName: e.target.value })} />
              </div>
              <div className="col-4">
                <input type="number" className="form-control form-control-sm" placeholder="Age" min={1} max={120} required value={newPass.age} onChange={(e) => setNewPass({ ...newPass, age: e.target.value })} />
              </div>
              <div className="col-4">
                <select className="form-select form-select-sm" value={newPass.gender} onChange={(e) => setNewPass({ ...newPass, gender: e.target.value })}>
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
              <div className="col-4 d-grid">
                <button className="btn btn-sm btn-bc-primary">Add</button>
              </div>
            </form>

            {passengers.length === 0 ? (
              <p className="small text-muted mb-0">No saved passengers yet. Add frequent travellers for faster checkout.</p>
            ) : (
              <ul className="list-group list-group-flush">
                {passengers.map((p) => (
                  <li key={p.id} className="list-group-item d-flex justify-content-between align-items-center px-0">
                    <div>
                      <strong>{p.fullName}</strong>
                      <div className="small text-muted">{p.age} yrs &bull; {p.gender}</div>
                    </div>
                    <button className="btn btn-sm btn-outline-danger" onClick={() => deletePassenger(p.id)}>
                      <i className="bi bi-trash" />
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
