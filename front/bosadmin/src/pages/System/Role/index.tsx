import { Card, Table, Tag, type TableColumnsType } from 'antd'

interface RoleRow {
  id: number
  roleName: string
  roleKey: string
  status: '启用' | '停用'
  remark: string
}

const columns: TableColumnsType<RoleRow> = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '角色名称', dataIndex: 'roleName' },
  { title: '权限字符', dataIndex: 'roleKey' },
  {
    title: '状态',
    dataIndex: 'status',
    width: 100,
    render: (value: string) => <Tag color={value === '启用' ? 'success' : 'default'}>{value}</Tag>,
  },
  { title: '备注', dataIndex: 'remark' },
]

const data: RoleRow[] = [
  { id: 1, roleName: '超级管理员', roleKey: 'admin', status: '启用', remark: '拥有全部权限' },
  { id: 2, roleName: '普通用户', roleKey: 'common', status: '启用', remark: '基础访问权限' },
]

export default function RoleManage() {
  return (
    <Card className="page-card" title="角色管理">
      <Table rowKey="id" columns={columns} dataSource={data} pagination={false} />
    </Card>
  )
}
