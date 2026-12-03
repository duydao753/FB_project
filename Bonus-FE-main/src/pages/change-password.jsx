// Trang Đổi mật khẩu (dùng chung cho mọi vai trò đã đăng nhập).
import { Card } from 'antd';
import { useNavigate } from 'react-router-dom';
import { homeFor, useAuth } from '@entities/user.jsx';
import { Page, PageBar } from '@shared/ui.jsx';
import { ChangePasswordForm } from '@features/change-password.jsx';

export function ChangePasswordPage() {
  const { user } = useAuth();
  const navigate = useNavigate();

  return (
    <Page size="narrow">
      <PageBar title="Đổi mật khẩu" subtitle="Cập nhật mật khẩu mới cho tài khoản đang đăng nhập" />
      <Card className="lift">
        <ChangePasswordForm onDone={() => navigate(homeFor(user?.role), { replace: true })} />
      </Card>
    </Page>
  );
}
