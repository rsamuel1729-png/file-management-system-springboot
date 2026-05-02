document.addEventListener('DOMContentLoaded', () => {

    // ── State ──────────────────────────────────────────────────────────────────
    let currentUser = null;
    let sessionId   = null;
    let allFiles    = [];   // local cache for modal lookups

    // ── DOM helpers ────────────────────────────────────────────────────────────
    const $ = id => document.getElementById(id);
    const $q = sel => document.querySelector(sel);

    const loginView    = $('login-view');
    const dashboardView = $('dashboard-view');
    const loginForm    = $('login-form');
    const registerForm = $('register-form');
    const loginPane    = $('login-pane');
    const registerPane = $('register-pane');
    const welcomePane   = $('welcome-pane');
    const btnWelcomeReg = $('welcome-show-register');
    const btnWelcomeLog = $('welcome-show-login');
    const backBtns      = document.querySelectorAll('.back-to-welcome');

    const btnLogout    = $('btn-logout');
    const navItems     = document.querySelectorAll('.nav-item');
    const contentSections = document.querySelectorAll('.content-section');
    const sectionTitle = $('current-section-title');
    const navSystem    = $('nav-system');
    const navEnc       = $('nav-enc');
    const navKey       = $('nav-key');
    const navFm        = $('nav-fm');
    const navLabelSys  = $('nav-label-system');

    // ── Toast ──────────────────────────────────────────────────────────────────
    const showToast = (msg, type = 'success') => {
        const c = $('toast-container');
        const t = document.createElement('div');
        t.className = `toast ${type}`;
        const ico = type === 'success' ? 'fa-check-circle' : 'fa-circle-exclamation';
        t.innerHTML = `<i class="fa-solid ${ico}"></i><span>${msg}</span>`;
        c.appendChild(t);
        setTimeout(() => { t.style.opacity = '0'; setTimeout(() => t.remove(), 400); }, 3000);
    };

    const headers = () => ({
        'Content-Type': 'application/json',
        'UserId': currentUser ? currentUser.userId : ''
    });

    // ── Info Grid Builder ──────────────────────────────────────────────────────
    const iconFor = (key) => {
        const map = {
            id:'purple', name:'purple', status:'green', date:'blue', version:'blue',
            time:'blue', level:'yellow', policy:'yellow', location:'blue',
            length:'green', count:'green', owner:'purple', email:'blue',
            phone:'blue', role:'purple', backup:'green', mode:'blue',
        };
        const colors = ['purple','green','yellow','blue','red'];
        const matched = Object.entries(map).find(([k]) => key.toLowerCase().includes(k));
        return matched ? matched[1] : colors[key.length % colors.length];
    };

    const iconClass = (key) => {
        if (key.toLowerCase().includes('id'))       return 'fa-fingerprint';
        if (key.toLowerCase().includes('name'))     return 'fa-tag';
        if (key.toLowerCase().includes('status'))   return 'fa-circle-dot';
        if (key.toLowerCase().includes('date') || key.toLowerCase().includes('time')) return 'fa-calendar';
        if (key.toLowerCase().includes('level'))    return 'fa-layer-group';
        if (key.toLowerCase().includes('email'))    return 'fa-envelope';
        if (key.toLowerCase().includes('phone'))    return 'fa-phone';
        if (key.toLowerCase().includes('role'))     return 'fa-user-shield';
        if (key.toLowerCase().includes('key'))      return 'fa-key';
        if (key.toLowerCase().includes('count') || key.toLowerCase().includes('files')) return 'fa-hashtag';
        if (key.toLowerCase().includes('version'))  return 'fa-code-branch';
        return 'fa-info-circle';
    };

    const buildInfoGrid = (containerId, data) => {
        const el = $(containerId);
        el.innerHTML = '';
        Object.entries(data).forEach(([key, val]) => {
            const label = key.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase());
            const color = iconFor(key);
            const icon  = iconClass(key);
            el.innerHTML += `
                <div class="info-card">
                    <div class="info-card-icon ${color}"><i class="fa-solid ${icon}"></i></div>
                    <div class="info-card-body">
                        <label>${label}</label>
                        <p>${val !== null && val !== undefined ? val : '—'}</p>
                    </div>
                </div>`;
        });
    };

    // ── Navigation ─────────────────────────────────────────────────────────────
    navItems.forEach(item => {
        item.addEventListener('click', () => {
            navItems.forEach(n => n.classList.remove('active'));
            item.classList.add('active');
            const t = item.getAttribute('data-target');
            contentSections.forEach(s => s.classList.remove('active-section'));
            $(t).classList.add('active-section');
            sectionTitle.textContent = item.textContent.trim();

            if (t === 'my-files-section')   loadFiles();
            if (t === 'system-section')     loadSystemData();
            if (t === 'profile-section')    loadProfile();
            if (t === 'access-section')     loadAccessControls();
            if (t === 'encprofile-section') loadEncryptionProfile();
            if (t === 'keymgr-section')     loadKeyManager();
            if (t === 'filemgr-section')    loadFileManager();
        });
    });

    $('btn-refresh').addEventListener('click', () => {
        const active = $q('.nav-item.active')?.getAttribute('data-target');
        if (active === 'my-files-section')   loadFiles();
        if (active === 'system-section')     loadSystemData();
        if (active === 'profile-section')    loadProfile();
        if (active === 'access-section')     loadAccessControls();
        if (active === 'encprofile-section') loadEncryptionProfile();
        if (active === 'keymgr-section')     loadKeyManager();
        if (active === 'filemgr-section')    loadFileManager();
    });

    // ── Auth ───────────────────────────────────────────────────────────────────
    if (btnWelcomeReg) btnWelcomeReg.addEventListener('click', () => {
        welcomePane.style.display = 'none';
        registerPane.style.display = 'block';
    });

    if (btnWelcomeLog) btnWelcomeLog.addEventListener('click', () => {
        welcomePane.style.display = 'none';
        loginPane.style.display = 'block';
    });

    backBtns.forEach(btn => btn.addEventListener('click', (e) => {
        e.preventDefault();
        loginPane.style.display = 'none';
        registerPane.style.display = 'none';
        welcomePane.style.display = 'block';
    }));

    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = $('reg-username').value;
        const email    = $('reg-email').value;
        const password = $('reg-password').value;
        const btn = registerForm.querySelector('button');
        const orig = btn.innerHTML;
        btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Creating Account...';
        btn.disabled = true;

        try {
            const res = await fetch('/api/auth/register', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({username, email, password})
            });
            const data = await res.json();
            if (res.ok) {
                showToast('Account created successfully! Please sign in.');
                registerForm.reset();
                registerPane.style.display = 'none';
                loginPane.style.display = 'block';
                $('username').value = username; // Pre-fill for convenience
            } else {
                showToast(data.error || 'Registration failed', 'error');
            }
        } catch (_) {
            showToast('Server connection failed', 'error');
        } finally {
            btn.innerHTML = orig;
            btn.disabled = false;
        }
    });

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = $('username').value;
        const password = $('password').value;
        const btn = loginForm.querySelector('button');
        const orig = btn.innerHTML;
        btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Authenticating...';
        try {
            const res  = await fetch('/api/auth/login', { method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify({username,password}) });
            const data = await res.json();
            if (res.ok) {
                currentUser = data.user; sessionId = data.sessionId;
                $('user-display-name').textContent = currentUser.username;
                $('user-role').textContent         = currentUser.role;
                if (currentUser.role === 'Admin') {
                    [navSystem,navEnc,navKey,navFm,navLabelSys].forEach(el => el.style.display='');
                }
                loginView.classList.remove('active-view');
                dashboardView.classList.add('active-view');
                showToast('Welcome, ' + currentUser.username + '!');
                loadFiles();
            } else showToast(data.error || 'Login failed', 'error');
        } catch (_) { showToast('Server connection failed', 'error'); }
        finally     { btn.innerHTML = orig; }
    });

    btnLogout.addEventListener('click', async () => {
        try { await fetch('/api/auth/logout',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({sessionId})}); } catch(_){}
        currentUser = null; sessionId = null; allFiles = [];
        loginForm.reset();
        [navSystem,navEnc,navKey,navFm,navLabelSys].forEach(el => el.style.display='none');
        dashboardView.classList.remove('active-view');
        loginView.classList.add('active-view');
        loginPane.style.display = 'none';
        registerPane.style.display = 'none';
        welcomePane.style.display = 'block';
        showToast('Logged out successfully');
    });

    // ── Files ──────────────────────────────────────────────────────────────────
    const loadFiles = async () => {
        try {
            const res = await fetch('/api/files', {headers:headers()});
            allFiles  = await res.json();
            renderFiles(allFiles);
        } catch(_) { showToast('Failed to load files','error'); }
    };

    const renderFiles = (files) => {
        const grid = $('files-grid');
        grid.innerHTML = '';
        $('no-files-message').style.display = files.length ? 'none' : 'block';
        files.forEach(file => {
            const enc  = file.isEncrypted;
            const size = (file.fileSize / 1024).toFixed(2) + ' KB';
            let icon = 'fa-file-lines';
            if (file.fileType === 'PDF') icon = 'fa-file-pdf';
            if (['JPG','PNG','GIF'].includes(file.fileType)) icon = 'fa-file-image';
            if (enc) icon = 'fa-file-shield';

            const card = document.createElement('div');
            card.className = 'glass-card file-card';
            card.innerHTML = `
                <div class="file-icon"><i class="fa-solid ${icon}"></i></div>
                <div class="file-info">
                    <h4 title="${file.fileName}">${file.fileName}</h4>
                    <p>${size} &bull; ${(file.lastModifiedDate||'').split(' ')[0] || 'N/A'}</p>
                    <span class="file-status ${enc ? 'status-encrypted':'status-decrypted'}">
                        <i class="fa-solid ${enc?'fa-lock':'fa-lock-open'}"></i>
                        ${enc ? 'AES-256-GCM Encrypted' : 'Unencrypted'}
                    </span>
                </div>
                <div class="file-actions">
                    <button class="btn-action" onclick="openFileModal('${file.fileId}')" title="View file">
                        <i class="fa-solid fa-eye"></i> View
                    </button>
                    <button class="btn-action ${enc?'btn-success':''}"
                        onclick="promptEncryption('${file.fileId}',${enc})"
                        title="${enc?'Decrypt':'Encrypt'}">
                        <i class="fa-solid ${enc?'fa-unlock':'fa-lock'}"></i>
                        ${enc ? 'Decrypt' : 'Encrypt'}
                    </button>
                    <button class="btn-action btn-danger" onclick="deleteFile('${file.fileId}')" title="Delete">
                        <i class="fa-solid fa-trash"></i>
                    </button>
                </div>`;
            grid.appendChild(card);
        });
    };

    // ── Upload (typed) ─────────────────────────────────────────────────────────
    $('upload-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const fileName = $('upload-filename').value;
        const content  = $('upload-content').value;
        try {
            const res  = await fetch('/api/files/upload',{method:'POST',headers:headers(),body:JSON.stringify({fileName,content})});
            const data = await res.json();
            if (res.ok) { showToast(data.message); $('upload-form').reset(); $q('[data-target="my-files-section"]').click(); }
            else showToast(data.error,'error');
        } catch(_) { showToast('Upload failed','error'); }
    });

    // ── Upload tabs ────────────────────────────────────────────────────────────
    window.switchUploadTab = (tab) => {
        $('upload-form').style.display      = tab === 'text' ? '' : 'none';
        $('disk-upload-form').style.display = tab === 'disk' ? '' : 'none';
        $('tab-text').classList.toggle('active', tab === 'text');
        $('tab-disk').classList.toggle('active', tab === 'disk');
    };

    // ── Disk upload ────────────────────────────────────────────────────────────
    const diskInput   = $('disk-file-input');
    const dropZone    = $('disk-drop-zone');
    const diskNameLbl = $('disk-selected-name');
    let diskFile = null;

    diskInput.addEventListener('change', () => {
        diskFile = diskInput.files[0];
        diskNameLbl.textContent = diskFile ? `Selected: ${diskFile.name}` : '';
    });

    dropZone.addEventListener('dragover', (e) => { e.preventDefault(); dropZone.classList.add('drag-over'); });
    dropZone.addEventListener('dragleave', () => dropZone.classList.remove('drag-over'));
    dropZone.addEventListener('drop', (e) => {
        e.preventDefault(); dropZone.classList.remove('drag-over');
        diskFile = e.dataTransfer.files[0];
        diskNameLbl.textContent = diskFile ? `Selected: ${diskFile.name}` : '';
    });

    $('disk-upload-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!diskFile) { showToast('Please select a file first', 'error'); return; }
        const reader = new FileReader();
        reader.onload = async (ev) => {
            const content  = ev.target.result;
            const fileName = diskFile.name;
            try {
                const res  = await fetch('/api/files/upload',{method:'POST',headers:headers(),body:JSON.stringify({fileName,content})});
                const data = await res.json();
                if (res.ok) { showToast(`${fileName} uploaded successfully!`); diskFile = null; diskNameLbl.textContent = ''; $q('[data-target="my-files-section"]').click(); }
                else showToast(data.error,'error');
            } catch(_) { showToast('Upload failed','error'); }
        };
        reader.readAsText(diskFile);
    });

    // ── Profile ────────────────────────────────────────────────────────────────
    const loadProfile = async () => {
        try {
            const res  = await fetch('/api/system/profile', {headers:headers()});
            const data = await res.json();
            if (res.ok) buildInfoGrid('profile-grid', data);
        } catch(_) { showToast('Failed to load profile','error'); }
    };

    // ── Access Control ─────────────────────────────────────────────────────────
    const loadAccessControls = async () => {
        try {
            const res  = await fetch('/api/system/access-controls', {headers:headers()});
            const list = await res.json();
            const tbody = $('access-table-body');
            tbody.innerHTML = '';
            list.forEach(ac => {
                const tr = document.createElement('tr');
                const perm = (ok) => `<i class="fa-solid ${ok?'fa-check perm-yes':'fa-xmark perm-no'}"></i>`;
                tr.innerHTML = `
                    <td>${ac.accessId}</td>
                    <td>${ac.fileId}</td>
                    <td><span class="file-status status-encrypted">${ac.accessLevel||'N/A'}</span></td>
                    <td>${perm(ac.permissionRead)}</td>
                    <td>${perm(ac.permissionWrite)}</td>
                    <td>${perm(ac.permissionDelete)}</td>
                    <td>${perm(ac.permissionShare)}</td>
                    <td>${ac.grantedBy}</td>
                    <td>${ac.accessStatus}</td>
                    <td>${ac.expiryDate}</td>`;
                tbody.appendChild(tr);
            });
        } catch(_) { showToast('Failed to load access controls','error'); }
    };

    // ── Encryption Profile ─────────────────────────────────────────────────────
    const loadEncryptionProfile = async () => {
        try {
            const res  = await fetch('/api/system/encryption-profile', {headers:headers()});
            const data = await res.json();
            buildInfoGrid('encprofile-grid', data);
        } catch(_) { showToast('Failed to load encryption profile','error'); }
    };

    // ── Key Manager ────────────────────────────────────────────────────────────
    const loadKeyManager = async () => {
        try {
            const res  = await fetch('/api/system/key-manager', {headers:headers()});
            const data = await res.json();
            buildInfoGrid('keymgr-grid', data);
        } catch(_) { showToast('Failed to load key manager','error'); }
    };

    // ── File Manager Status ────────────────────────────────────────────────────
    const loadFileManager = async () => {
        try {
            const res  = await fetch('/api/system/file-manager', {headers:headers()});
            const data = await res.json();
            buildInfoGrid('filemgr-grid', data);
        } catch(_) { showToast('Failed to load file manager status','error'); }
    };

    // ── System / Admin ─────────────────────────────────────────────────────────
    const loadSystemData = async () => {
        if (!currentUser || currentUser.role !== 'Admin') return;
        try {
            const statsRes = await fetch('/api/system/status', {headers:headers()});
            if (statsRes.ok) {
                const s = await statsRes.json();
                $('stat-files').textContent   = s.activeFilesCount;
                $('stat-storage').textContent = s.storageUsagePercent + '%';
            }

            const logsRes = await fetch('/api/system/logs', {headers:headers()});
            if (logsRes.ok) {
                const logs = await logsRes.json();
                const tbody = $('logs-table-body');
                tbody.innerHTML = '';
                logs.slice().reverse().slice(0,50).forEach(log => {
                    const tr = document.createElement('tr');
                    tr.innerHTML = `<td>${log.timestamp}</td><td><span class="file-status status-decrypted">${log.actionType}</span></td><td>${log.userId}</td><td>${log.actionDescription}</td>`;
                    tbody.appendChild(tr);
                });
            }

            const sessRes = await fetch('/api/system/sessions', {headers:headers()});
            if (sessRes.ok) {
                const sessions = await sessRes.json();
                const tbody = $('sessions-table-body');
                tbody.innerHTML = '';
                sessions.slice().reverse().forEach(s => {
                    const tr = document.createElement('tr');
                    const cls = s.sessionStatus === 'Active Session' ? 'status-encrypted' : 'status-decrypted';
                    tr.innerHTML = `<td>${s.loginTime}</td><td>${s.sessionId}</td><td>${s.userId}</td><td><span class="file-status ${cls}">${s.sessionStatus}</span></td><td>${s.ipAddress}</td><td>${s.deviceType}</td>`;
                    tbody.appendChild(tr);
                });
            }
        } catch(e) { showToast('Failed to load system data','error'); }
    };

    // ── File View Modal ────────────────────────────────────────────────────────
    window.openFileModal = async (fileId) => {
        const file = allFiles.find(f => f.fileId === fileId);
        if (!file) { showToast('File not found','error'); return; }

        $('modal-filename').textContent = file.fileName;
        const encBadge = $('modal-enc-badge');
        encBadge.style.display = file.isEncrypted ? 'flex' : 'none';

        // Content tab – always show what we have (encrypted bytes shown as base64)
        const pre = $('modal-filecontent');
        if (file.isEncrypted) {
            pre.textContent = '── Encrypted Content (AES-256-GCM / Base64) ──\n\n' + (file.fileContent || '');
        } else {
            pre.textContent = file.fileContent || '(empty file)';
        }

        // Metadata tab
        const metaData = {
            'File ID':            file.fileId,
            'File Name':          file.fileName,
            'Owner ID':           file.ownerId,
            'File Type':          file.fileType,
            'File Size':          (file.fileSize||0) + ' bytes',
            'Status':             file.fileStatus,
            'Encrypted':          file.isEncrypted ? 'Yes (AES-256-GCM)' : 'No',
            'Encryption Type':    file.encryptionType,
            'Checksum':           file.checksum,
            'Path':               file.filePath,
            'Created':            file.creationDate,
            'Last Modified':      file.lastModifiedDate,
            'Access Level':       file.accessLevel,
            'Category':           file.fileCategory,
            'Priority':           file.filePriority,
            'Version':            file.version,
            'Location':           file.fileLocation,
            'Backup Status':      file.backupStatus,
            'Remarks':            file.remarks,
        };
        const metaGrid = $('modal-meta-grid');
        metaGrid.innerHTML = '';
        Object.entries(metaData).forEach(([k,v]) => {
            metaGrid.innerHTML += `<div class="meta-item"><label>${k}</label><p>${v||'—'}</p></div>`;
        });

        // Access tab
        try {
            const acRes  = await fetch('/api/system/access-controls', {headers:headers()});
            const acList = await acRes.json();
            const ac     = acList.find(a => a.fileId === fileId);
            const accessGrid = $('modal-access-grid');
            accessGrid.innerHTML = '';
            if (ac) {
                const perm = (label, ok) => `<div class="meta-item"><label>${label}</label><p class="${ok?'perm-yes':'perm-no'}">${ok?'✔ Granted':'✘ Denied'}</p></div>`;
                accessGrid.innerHTML = `
                    <div class="meta-item"><label>Access ID</label><p>${ac.accessId}</p></div>
                    <div class="meta-item"><label>Access Level</label><p>${ac.accessLevel}</p></div>
                    <div class="meta-item"><label>Policy</label><p>${ac.policyName}</p></div>
                    <div class="meta-item"><label>Status</label><p>${ac.accessStatus}</p></div>
                    <div class="meta-item"><label>Granted By</label><p>${ac.grantedBy}</p></div>
                    <div class="meta-item"><label>Granted Date</label><p>${ac.grantedDate}</p></div>
                    <div class="meta-item"><label>Expiry Date</label><p>${ac.expiryDate}</p></div>
                    <div class="meta-item"><label>Override Allowed</label><p>${ac.overrideAllowed?'Yes':'No'}</p></div>
                    ${perm('Read',ac.permissionRead)}${perm('Write',ac.permissionWrite)}
                    ${perm('Delete',ac.permissionDelete)}${perm('Share',ac.permissionShare)}`;
            } else {
                accessGrid.innerHTML = '<div class="meta-item"><label>Access</label><p>No access record found</p></div>';
            }
        } catch(_) {}

        // Reset tab to content
        switchModalTab('content');
        $('file-modal').classList.add('active');
    };

    window.switchModalTab = (tab) => {
        ['content','meta','access'].forEach(t => {
            $('tab-' + t + '-panel').style.display = t === tab ? '' : 'none';
            $('tab-' + t + '-btn').classList.toggle('active', t === tab);
        });
    };

    $q('.close-modal').addEventListener('click', () => $('file-modal').classList.remove('active'));
    $('file-modal').addEventListener('click', e => { if (e.target === $('file-modal')) $('file-modal').classList.remove('active'); });

    // ── Password Modal ─────────────────────────────────────────────────────────
    let pendingAction = null;

    window.promptEncryption = (fileId, isEncrypted) => {
        pendingAction = { fileId, mode: isEncrypted ? 'decrypt' : 'encrypt' };
        const pwIn = $('crypto-password');
        pwIn.value = ''; pwIn.type = 'password';
        $q('.toggle-pw-visibility i').className = 'fa-solid fa-eye';
        $('pw-strength-bar').style.display = 'none';
        $('pw-strength-label').textContent  = '';

        const isEnc = !isEncrypted;
        $('password-modal-icon').className = `fa-solid ${isEnc?'fa-lock':'fa-unlock'}`;
        $('pw-modal-icon-wrap').className  = `password-modal-icon${isEnc?'':' decrypt-icon'}`;
        $('password-modal-title').textContent  = isEnc ? 'Set Encryption Password' : 'Enter Decryption Password';
        $('password-modal-desc').textContent   = isEnc
            ? 'Set a strong password to lock this file. You will need it to decrypt later.'
            : 'Enter the password that was used to encrypt this file.';
        $('password-confirm-label').textContent = isEnc ? 'Encrypt File' : 'Decrypt File';

        $('password-modal').classList.add('active');
        setTimeout(() => pwIn.focus(), 100);
    };

    $('crypto-password').addEventListener('input', () => {
        const pw = $('crypto-password').value;
        if (!pw || pendingAction?.mode === 'decrypt') { $('pw-strength-bar').style.display='none'; $('pw-strength-label').textContent=''; return; }
        $('pw-strength-bar').style.display = 'block';
        let s = 0;
        if (pw.length >= 8)  s++;
        if (pw.length >= 12) s++;
        if (/[A-Z]/.test(pw)) s++;
        if (/[0-9]/.test(pw)) s++;
        if (/[^A-Za-z0-9]/.test(pw)) s++;
        const lvl = [{p:'20%',c:'#ef4444',l:'Weak'},{p:'40%',c:'#ef4444',l:'Weak'},{p:'60%',c:'#f59e0b',l:'Fair'},{p:'80%',c:'#38bdf8',l:'Good'},{p:'100%',c:'#10b981',l:'Strong'}][Math.min(s,4)];
        $('pw-strength-fill').style.width = lvl.p;
        $('pw-strength-fill').style.backgroundColor = lvl.c;
        $('pw-strength-label').className = `strength-label strength-${lvl.l.toLowerCase()}`;
        $('pw-strength-label').textContent = lvl.l;
    });

    $q('.toggle-pw-visibility').addEventListener('click', () => {
        const inp = $('crypto-password');
        const isText = inp.type === 'text';
        inp.type = isText ? 'password' : 'text';
        $q('.toggle-pw-visibility i').className = `fa-solid ${isText?'fa-eye':'fa-eye-slash'}`;
    });

    const closePasswordModal = () => { $('password-modal').classList.remove('active'); pendingAction = null; };
    $q('.close-password-modal').addEventListener('click', closePasswordModal);
    $('password-modal').addEventListener('click', e => { if (e.target === $('password-modal')) closePasswordModal(); });

    $('password-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!pendingAction) return;
        const {fileId, mode} = pendingAction;
        const password = $('crypto-password').value;
        const btn = $('password-confirm-btn');
        const orig = btn.innerHTML;
        btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Processing...';
        btn.disabled  = true;
        try {
            const res  = await fetch(`/api/files/${fileId}/${mode}`, {method:'POST',headers:headers(),body:JSON.stringify({password})});
            const data = await res.json();
            if (res.ok) { showToast(data.message); closePasswordModal(); loadFiles(); }
            else showToast(data.error, 'error');
        } catch(_) { showToast('Operation failed','error'); }
        finally { btn.innerHTML = orig; btn.disabled = false; }
    });

    // ── Delete ─────────────────────────────────────────────────────────────────
    window.deleteFile = async (fileId) => {
        if (!confirm('Permanently delete this file?')) return;
        try {
            const res  = await fetch(`/api/files/${fileId}`, {method:'DELETE',headers:headers()});
            const data = await res.json();
            if (res.ok) { showToast(data.message); loadFiles(); }
            else showToast(data.error, 'error');
        } catch(_) { showToast('Delete failed','error'); }
    };
});
