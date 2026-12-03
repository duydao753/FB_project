// Chức năng quản lý tài khoản nhân viên, khách hàng, duyệt tài khoản và khôi phục tài khoản đã xóa mềm
import { useState } from 'react';
import {
  App, Badge, Button, Card, Input, Modal, Popconfirm, Space, Table, Tag, Tooltip,
} from 'antd';
import {
  CheckOutlined, ClockCircleOutlined, CloseOutlined, DeleteOutlined, PlusOutlined, SearchOutlined, TeamOutlined, UndoOutlined, UserOutlined,
} from '@ant-design/icons';
import { fmt, useRequest } from '@shared/lib.js';
import { EmptyState, ErrorState, Page, PageBar } from '@shared/ui.jsx';
import { useAuth } from '@entities/user.jsx';
import {
  ACCOUNT_ROLE_COLOR, ACCOUNT_ROLE_LABEL, approveAccount, listAllAccounts, listCustomerAccounts,
  listPendingAccounts, listStaffAccounts, rejectAccount, restoreAccount,
} from '@entities/account.js';
import { DEPARTMENT_LABEL } from '@entities/staff.js';
import {
  CustomerAccountActions, CustomerAccountCard, CustomerAccountForm,
  StaffAccountActions, StaffAccountCard, StaffAccountForm,
} from '@features/manage-accounts.jsx';

// ─── Tab nhân viên ───────────────────────────────────────────────────────────
function StaffTab({ isManager }) {
  const { data, loading, error, reload } = useRequest(listStaffAccounts);
  const [q, setQ]           = useState('');
  const [selected, setSelected] = useState(null);  // { mode: 'view'|'edit'|'create', staff? }
  const close = () => { setSelected(null); reload(); };

  const kw = q.trim().toLowerCase();
  const filtered = (data || []).filter((s) =>
    !kw || [s.fullName, s.email, s.phone, s.role, s.department].some((v) => String(v || '').toLowerCase().includes(kw)),
  );

  const columns = [
    {
      title: 'Nhân viên',
      render: (_, s) => (
        <>
          <b>{s.fullName}</b>
          <div className="mu">{s.email}</div>
        </>
      ),
    },
    {
      title: 'Vai trò',
      dataIndex: 'role',
      render: (r) => <Tag color={ACCOUNT_ROLE_COLOR[r]}>{ACCOUNT_ROLE_LABEL[r] || r}</Tag>,
    },
    {
      title: 'Bộ phận',
      dataIndex: 'department',
      responsive: ['md'],
      render: (d) => DEPARTMENT_LABEL[d] || d || '–',
    },
    {
      title: 'Trạng thái',
      render: (_, s) => (
        <Tag color={s.active ? 'green' : 'default'}>
          {s.active ? 'Hoạt động' : 'Vô hiệu hóa'}
        </Tag>
      ),
    },
    {
      title: '',
      width: 80,
      render: (_, s) => (
        <Button size="small" onClick={() => setSelected({ mode: 'view', staff: s })}>
          Chi tiết
        </Button>
      ),
    },
  ];

  return (
    <>
      <Space style={{ marginBottom: 16 }} wrap>
        <Input
          allowClear
          prefix={<SearchOutlined />}
          placeholder="Tìm theo tên, email, vai trò, bộ phận…"
          value={q}
          onChange={(e) => setQ(e.target.value)}
          style={{ width: 320 }}
        />
        {isManager && (
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setSelected({ mode: 'create' })}>
            Tạo tài khoản nhân viên
          </Button>
        )}
      </Space>

      {error ? <ErrorState error={error} onRetry={reload} /> : (
        <Table
          rowKey="id"
          size="middle"
          loading={loading}
          dataSource={filtered}
          columns={columns}
          pagination={filtered.length > 15 ? { pageSize: 15, showSizeChanger: false } : false}
          locale={{ emptyText: <EmptyState text="Không tìm thấy tài khoản nhân viên nào." /> }}
        />
      )}

      {/* Modal chi tiết / sửa / tạo nhân viên */}
      <Modal
        open={Boolean(selected)}
        footer={null}
        width={680}
        destroyOnClose
        title={
          selected?.mode === 'create'
            ? 'Tạo tài khoản nhân viên mới'
            : `Tài khoản nhân viên: ${selected?.staff?.fullName}`
        }
        onCancel={() => setSelected(null)}
      >
        {selected?.mode === 'create' && <StaffAccountForm onDone={close} />}
        {selected && selected.mode !== 'create' && (
          <div className="stack" style={{ marginTop: 8 }}>
            <StaffAccountCard staff={selected.staff} />

            {isManager && (
              <>
                <h4 style={{ margin: '12px 0 4px' }}>Chỉnh sửa thông tin</h4>
                <StaffAccountForm initial={selected.staff} onDone={close} />
                <div style={{ marginTop: 12 }}>
                  <StaffAccountActions staff={selected.staff} onDone={close} />
                </div>
              </>
            )}
          </div>
        )}
      </Modal>
    </>
  );
}

// ─── Tab khách hàng ──────────────────────────────────────────────────────────
function CustomerTab() {
  const { data, loading, error, reload } = useRequest(listCustomerAccounts);
  const [q, setQ]               = useState('');
  const [selectedId, setSelectedId] = useState(null);
  const close = () => { setSelectedId(null); reload(); };

  const kw = q.trim().toLowerCase();
  const filtered = (data || []).filter((c) =>
    !kw || [c.fullName, c.email, c.phone, c.apartmentCode].some((v) => String(v || '').toLowerCase().includes(kw)),
  );
  const selected = (data || []).find((c) => c.id === selectedId) || null;

  const columns = [
    {
      title: 'Khách hàng',
      render: (_, c) => (
        <>
          <b>{c.fullName}</b>
          <div className="mu">{c.apartmentCode || '–'} · {c.email}</div>
        </>
      ),
    },
    {
      title: 'Liên hệ',
      dataIndex: 'phone',
      responsive: ['md'],
      render: (p) => p || '–',
    },
    {
      title: 'Trạng thái',
      render: (_, c) => (
        <Space wrap size={[4, 4]}>
          <Tag color={c.verifiedResident ? 'green' : 'orange'}>
            {c.verifiedResident ? 'Đã xác minh' : 'Chưa xác minh'}
          </Tag>
          {c.blocked && <Tag color="red">Bị khóa</Tag>}
        </Space>
      ),
    },
    {
      title: 'Spam',
      dataIndex: 'spamStrikes',
      responsive: ['lg'],
      render: (n) =>
        n > 0
          ? <Tooltip title={`${n} lần vi phạm`}><Badge count={n} color="volcano" /></Tooltip>
          : '–',
    },
    {
      title: '',
      width: 80,
      render: (_, c) => (
        <Button size="small" onClick={() => setSelectedId(c.id)}>
          Chi tiết
        </Button>
      ),
    },
  ];

  return (
    <>
      <Input
        allowClear
        prefix={<SearchOutlined />}
        placeholder="Tìm theo tên, mã căn hộ, email, số điện thoại…"
        value={q}
        onChange={(e) => setQ(e.target.value)}
        style={{ maxWidth: 400, marginBottom: 16 }}
      />

      {error ? <ErrorState error={error} onRetry={reload} /> : (
        <Table
          rowKey="id"
          size="middle"
          loading={loading}
          dataSource={filtered}
          columns={columns}
          pagination={filtered.length > 15 ? { pageSize: 15, showSizeChanger: false } : false}
          locale={{ emptyText: <EmptyState text="Không tìm thấy tài khoản khách hàng nào." /> }}
        />
      )}

      {/* Modal chi tiết khách hàng */}
      <Modal
        open={Boolean(selected)}
        footer={null}
        width={700}
        destroyOnClose
        title={selected ? `Tài khoản khách hàng: ${selected.fullName}` : ''}
        onCancel={() => setSelectedId(null)}
      >
        {selected && (
          <div className="stack" style={{ marginTop: 8 }}>
            <CustomerAccountCard customer={selected} />
            <h4 style={{ margin: '12px 0 4px' }}>Chỉnh sửa thông tin liên hệ</h4>
            <CustomerAccountForm profile={selected} onDone={close} />
            <div style={{ marginTop: 12 }}>
              <CustomerAccountActions customer={selected} onDone={close} />
            </div>
          </div>
        )}
      </Modal>
    </>
  );
}

// ─── Tab chờ duyệt (CS_MANAGER) ──────────────────────────────────────────────
function PendingTab() {
  const { message } = App.useApp();
  const { data, loading, error, reload } = useRequest(listPendingAccounts);
  const [busyId, setBusyId] = useState(null);

  const handleAction = async (accountId, action) => {
    setBusyId(accountId);
    try {
      if (action === 'approve') {
        await approveAccount(accountId);
        message.success('Đã duyệt tài khoản.');
      } else {
        await rejectAccount(accountId);
        message.success('Đã từ chối tài khoản.');
      }
      reload();
    } catch (e) {
      message.error(e?.message || 'Thao tác thất bại.');
    } finally {
      setBusyId(null);
    }
  };

  const columns = [
    {
      title: 'Cư dân',
      render: (_, r) => (
        <>
          <b>{r.fullName || r.username}</b>
          <div className="mu">{r.apartmentCode || '–'} · {r.email || r.username}</div>
        </>
      ),
    },
    {
      title: 'Liên hệ',
      dataIndex: 'phone',
      responsive: ['md'],
      render: (p) => p || '–',
    },
    {
      title: 'Loại cư dân',
      dataIndex: 'residentType',
      render: (t) => (
        <Tag color={t === 'TENANT' ? 'purple' : 'blue'}>
          {t === 'TENANT' ? 'Người thuê' : t === 'OWNER' ? 'Chủ hộ' : t || '–'}
        </Tag>
      ),
    },
    {
      title: 'Thao tác',
      width: 190,
      render: (_, r) => (
        <Space>
          <Popconfirm
            title="Duyệt tài khoản này?"
            okText="Duyệt"
            cancelText="Hủy"
            onConfirm={() => handleAction(r.accountId, 'approve')}
          >
            <Button type="primary" size="small" icon={<CheckOutlined />} loading={busyId === r.accountId}>
              Duyệt
            </Button>
          </Popconfirm>
          <Popconfirm
            title="Từ chối tài khoản này?"
            okText="Từ chối"
            cancelText="Hủy"
            okButtonProps={{ danger: true }}
            onConfirm={() => handleAction(r.accountId, 'reject')}
          >
            <Button danger size="small" icon={<CloseOutlined />} loading={busyId === r.accountId}>
              Từ chối
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return error ? <ErrorState error={error} onRetry={reload} /> : (
    <Table
      rowKey="accountId"
      size="middle"
      loading={loading}
      dataSource={data || []}
      columns={columns}
      pagination={(data || []).length > 15 ? { pageSize: 15, showSizeChanger: false } : false}
      locale={{ emptyText: <EmptyState text="Không có tài khoản nào đang chờ duyệt." /> }}
    />
  );
}

// ─── Tab tài khoản đã xóa mềm (chỉ CS_MANAGER) ───────────────────────────────
const BACKEND_ROLE_MAP = {
  CUSTOMER: 'customer',
  CS_STAFF: 'cs_staff',
  DEPT_STAFF: 'dept_staff',
  CS_MANAGER: 'manager',
};

function DeletedTab() {
  const { message } = App.useApp();
  const { data, loading, error, reload } = useRequest(() => listAllAccounts(true));
  const [busyId, setBusyId] = useState(null);

  const handleRestore = async (accountId) => {
    setBusyId(accountId);
    try {
      await restoreAccount(accountId);
      message.success('Đã khôi phục tài khoản.');
      reload();
    } catch (e) {
      message.error(e.message || 'Khôi phục thất bại.');
    } finally {
      setBusyId(null);
    }
  };

  if (error) return <ErrorState error={error} onRetry={reload} />;

  const deletedList = (data || []).filter((a) => a.deleted);
  const columns = [
    { title: 'Tên đăng nhập', dataIndex: 'username', render: (u) => <b>{u}</b> },
    {
      title: 'Vai trò',
      dataIndex: 'role',
      render: (r) => {
        const key = BACKEND_ROLE_MAP[r] || r;
        return <Tag color={ACCOUNT_ROLE_COLOR[key]}>{ACCOUNT_ROLE_LABEL[key] || r}</Tag>;
      },
    },
    { title: 'Xóa lúc', dataIndex: 'deletedAt', render: (d) => fmt(d) },
    {
      title: 'Thao tác',
      width: 140,
      render: (_, a) => (
        <Popconfirm title="Khôi phục tài khoản này?" onConfirm={() => handleRestore(a.accountId)} okText="Khôi phục">
          <Button size="small" icon={<UndoOutlined />} loading={busyId === a.accountId}>
            Khôi phục
          </Button>
        </Popconfirm>
      ),
    },
  ];

  return (
    <Table
      rowKey="accountId"
      size="middle"
      loading={loading}
      dataSource={deletedList}
      columns={columns}
      pagination={deletedList.length > 15 ? { pageSize: 15, showSizeChanger: false } : false}
      locale={{ emptyText: <EmptyState text="Không có tài khoản nào đã xóa mềm." /> }}
    />
  );
}

// ─── Page chính ──────────────────────────────────────────────────────────────
import { Tabs } from 'antd';

export function AccountManagementPage() {
  const { user } = useAuth();
  const isManager = user?.role === 'manager';

  const tabs = [
    ...(isManager ? [{
      key: 'pending',
      label: (
        <Space>
          <ClockCircleOutlined />
          Chờ duyệt
        </Space>
      ),
      children: <PendingTab />,
    }] : []),
    {
      key: 'staff',
      label: (
        <Space>
          <TeamOutlined />
          Tài khoản nhân viên
        </Space>
      ),
      children: <StaffTab isManager={isManager} />,
    },
    {
      key: 'customer',
      label: (
        <Space>
          <UserOutlined />
          Tài khoản khách hàng
        </Space>
      ),
      children: <CustomerTab />,
    },
    ...(isManager ? [{
      key: 'deleted',
      label: (
        <Space>
          <DeleteOutlined />
          Đã xóa
        </Space>
      ),
      children: <DeletedTab />,
    }] : []),
  ];

  return (
    <Page>
      <PageBar
        title="Quản lý tài khoản"
        subtitle={
          isManager
            ? 'Quản lý toàn bộ tài khoản nhân viên CSKH và khách hàng thuộc hệ thống'
            : 'Tra cứu và xử lý tài khoản khách hàng thuộc phạm vi chăm sóc'
        }
      />
      <Card styles={{ body: { padding: 16 } }}>
        <Tabs items={tabs} destroyInactiveTabPane />
      </Card>
    </Page>
  );
}
