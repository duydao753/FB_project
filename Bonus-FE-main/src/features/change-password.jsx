// Chức năng đổi mật khẩu cho người dùng đang đăng nhập
import { Button, Form, Input } from 'antd';
import { LockOutlined } from '@ant-design/icons';
import { api } from '@shared/api.js';
import { isStrongPassword } from '@shared/lib.js';
import { useAction } from '@shared/ui.jsx';

const changePassword = (currentPassword, newPassword) =>
  api('/api/auth/change-password', { method: 'POST', body: { currentPassword, newPassword } });

export function ChangePasswordForm({ onDone }) {
  const [form] = Form.useForm();
  const [submit, loading] = useAction(
    async ({ currentPassword, newPassword }) => {
      await changePassword(currentPassword, newPassword);
      form.resetFields();
    },
    { form, success: 'Đổi mật khẩu thành công.', onDone },
  );

  return (
    <Form form={form} layout="vertical" requiredMark={false} onFinish={submit}>
      <Form.Item
        name="currentPassword"
        label="Mật khẩu hiện tại"
        rules={[{ required: true, message: 'Vui lòng nhập mật khẩu hiện tại.' }]}
      >
        <Input.Password prefix={<LockOutlined />} placeholder="Nhập mật khẩu hiện tại" autoComplete="current-password" />
      </Form.Item>
      <Form.Item
        name="newPassword"
        label="Mật khẩu mới"
        extra="Tối thiểu 8 ký tự, gồm chữ và số."
        rules={[
          {
            validator: (_, v) =>
              isStrongPassword(v)
                ? Promise.resolve()
                : Promise.reject(new Error('Mật khẩu mới tối thiểu 8 ký tự, gồm chữ và số.')),
          },
        ]}
      >
        <Input.Password prefix={<LockOutlined />} placeholder="Nhập mật khẩu mới" autoComplete="new-password" />
      </Form.Item>
      <Form.Item
        name="confirmPassword"
        label="Nhập lại mật khẩu mới"
        dependencies={['newPassword']}
        rules={[
          ({ getFieldValue }) => ({
            validator: (_, v) =>
              v && v === getFieldValue('newPassword')
                ? Promise.resolve()
                : Promise.reject(new Error('Mật khẩu nhập lại không khớp.')),
          }),
        ]}
      >
        <Input.Password prefix={<LockOutlined />} placeholder="Nhập lại mật khẩu mới" autoComplete="new-password" />
      </Form.Item>
      <Button type="primary" htmlType="submit" loading={loading} className="btn-accent">
        Đổi mật khẩu
      </Button>
    </Form>
  );
}
