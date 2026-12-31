import { Card, Col, Row, Statistic, Tag, Typography } from 'antd'
import {
  BellOutlined,
  EyeOutlined,
  TeamOutlined,
  UserOutlined,
  ArrowUpOutlined,
} from '@ant-design/icons'
import { useAppSelector } from '@/hooks/store'

const { Title, Paragraph } = Typography

export default function Dashboard() {
  const userInfo = useAppSelector((state) => state.auth.userInfo)

  return (
    <div>
      <Card className="page-card" styles={{ body: { padding: '24px 28px' } }}>
        <Title level={4} style={{ marginTop: 0, marginBottom: 8 }}>
          欢迎回来{userInfo?.userName ? `，${userInfo.userName}` : ''}
        </Title>
        <Paragraph style={{ marginBottom: 0 }} type="secondary">
          bosadmin 管理后台已就绪，可通过右上角主题按钮切换皮肤、布局与主题风格。
        </Paragraph>
      </Card>

      <Row gutter={16} style={{ marginTop: 16 }}>
        <Col xs={24} sm={12} xl={6}>
          <Card className="page-card">
            <Statistic
              title="用户总数"
              value={128}
              prefix={<UserOutlined />}
              suffix={<ArrowUpOutlined style={{ fontSize: 12, color: '#52c41a' }} />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} xl={6}>
          <Card className="page-card">
            <Statistic title="在线用户" value={32} prefix={<TeamOutlined />} />
          </Card>
        </Col>
        <Col xs={24} sm={12} xl={6}>
          <Card className="page-card">
            <Statistic title="今日访问" value={1024} prefix={<EyeOutlined />} />
          </Card>
        </Col>
        <Col xs={24} sm={12} xl={6}>
          <Card className="page-card">
            <Statistic title="待处理消息" value={8} prefix={<BellOutlined />} />
          </Card>
        </Col>
      </Row>

      <Card className="page-card" title="项目技术栈" style={{ marginTop: 16 }}>
        <Tag color="blue">React 19</Tag>
        <Tag color="cyan">Vite</Tag>
        <Tag color="geekblue">TypeScript</Tag>
        <Tag color="purple">Axios</Tag>
        <Tag color="green">React Router</Tag>
        <Tag color="orange">Redux Toolkit</Tag>
        <Tag color="magenta">Ant Design</Tag>
      </Card>
    </div>
  )
}
