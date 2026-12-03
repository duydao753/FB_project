// Chức năng trang đặt lại mật khẩu từ link xác thực trong email
import { Link, useSearchParams } from 'react-router-dom';
import { Page } from '@shared/ui.jsx';
import { AuthShell } from '@widgets/auth-shell.jsx';
import { ResetPasswordForm } from '@features/password-reset.jsx';

export function ResetPasswordPage() {
  const [params] = useSearchParams();
  return (
    <Page>
      <AuthShell title="Đặt lại mật khẩu" subtitle="Tạo mật khẩu mới cho tài khoản của bạn."
        footer={<Link to="/login">← Về đăng nhập</Link>}>
        <ResetPasswordForm token={params.get('token')} />
      </AuthShell>
    </Page>
  );
}
