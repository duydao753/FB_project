// Chức năng trang báo cáo thống kê tổng quan cho Quản lý
import { Link } from 'react-router-dom';
import { Button } from 'antd';
import { ArrowRightOutlined } from '@ant-design/icons';
import { useRequest } from '@shared/lib.js';
import { ErrorState, Loading, Page, PageBar } from '@shared/ui.jsx';
import { getDashboard } from '@entities/ticket.jsx';
import { DashboardStats } from '@widgets/ticket-stats.jsx';

export function DashboardPage() {
  const { data, loading, error, reload } = useRequest(getDashboard);
  return (
    <Page>
      <PageBar title="Báo cáo thống kê" subtitle="Tổng quan tình hình xử lý phản hồi của cư dân"
        extra={<Link to="/manager/escalated"><Button type="primary" className="btn-accent">Phiếu chuyển cấp / chờ duyệt <ArrowRightOutlined /></Button></Link>} />
      {loading ? <Loading /> : error ? <ErrorState error={error} onRetry={reload} /> : <DashboardStats data={data} />}
    </Page>
  );
}
