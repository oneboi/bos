import { Button, Card, Space, Table, type TableColumnsType } from 'antd'
import { PlusOutlined } from '@ant-design/icons'

interface UserRow {
  id: number
  userName: string
  age: number
  email: string
  createTime: string
}

const columns: TableColumnsType<UserRow> = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '用户名', dataIndex: 'userName' },
  { title: '年龄', dataIndex: 'age', width: 100 },
  { title: '邮箱', dataIndex: 'email' },
  { title: '创建时间', dataIndex: 'createTime', width: 200 },
]

const data: UserRow[] = [
  {
    id: 1,
    userName: 'admin',
    age: 18,
    email: 'admin@example.com',
    createTime: '2026-12-30 11:12:48',
  },
]

export default function UserManage() {
  return (
    <Card
      className="page-card"
      title="用户管理"
      extra={
        <Space>
          <Button type="primary" icon={<PlusOutlined />}>
            新增用户
          </Button>
        </Space>
      }
    >
      <Table rowKey="id" columns={columns} dataSource={data} pagination={{ pageSize: 10 }} />
    </Card>
  )
}
