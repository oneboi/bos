import { Card, Descriptions, Tag } from 'antd'

export default function About() {
  return (
    <Card className="page-card" title="关于 bosadmin">
      <Descriptions column={1} bordered size="middle">
        <Descriptions.Item label="项目名称">bosadmin</Descriptions.Item>
        <Descriptions.Item label="技术栈">
          <Tag color="blue">React</Tag>
          <Tag color="cyan">Vite</Tag>
          <Tag color="geekblue">TypeScript</Tag>
          <Tag color="purple">Axios</Tag>
          <Tag color="green">React Router</Tag>
          <Tag color="orange">Redux Toolkit</Tag>
          <Tag color="magenta">Ant Design</Tag>
        </Descriptions.Item>
        <Descriptions.Item label="功能特性">
          多布局切换、主题颜色、暗黑模式、灰色/色弱模式、紧凑主题、菜单折叠等
        </Descriptions.Item>
      </Descriptions>
    </Card>
  )
}
