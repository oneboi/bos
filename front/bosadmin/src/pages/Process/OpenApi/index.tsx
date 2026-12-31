import { useCallback, useEffect, useState } from 'react'
import {
  App,
  Button,
  Card,
  Col,
  Form,
  Input,
  Modal,
  Popconfirm,
  Row,
  Select,
  Space,
  Switch,
  Table,
  Tag,
  type TableColumnsType,
} from 'antd'
import { PlusOutlined, ReloadOutlined, SearchOutlined } from '@ant-design/icons'
import {
  createOpenApi,
  deleteOpenApi,
  getOpenApiPage,
  updateOpenApi,
  type OpenApiItem,
} from '@/api/openApi'

const METHOD_COLORS: Record<string, string> = {
  GET: 'blue',
  POST: 'green',
  PUT: 'orange',
  DELETE: 'red',
  PATCH: 'purple',
}

const HANDLER_TYPE_MAP: Record<number, string> = {
  0: '业务流程',
  1: '代码',
  2: '指定系统方法',
}

const ENABLE_OPTIONS = [
  { label: '全部', value: 'all' },
  { label: '启用', value: 'true' },
  { label: '停用', value: 'false' },
]

function formatTime(value?: string) {
  if (!value) return '-'
  return value.replace('T', ' ').slice(0, 19)
}

export default function OpenApiManage() {
  const { message } = App.useApp()
  const [form] = Form.useForm<OpenApiItem>()

  const [data, setData] = useState<OpenApiItem[]>([])
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(false)
  const [current, setCurrent] = useState(1)
  const [size, setSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [enableFilter, setEnableFilter] = useState<'all' | 'true' | 'false'>('all')

  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<OpenApiItem | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const fetchData = useCallback(
    async (page = current, pageSize = size) => {
      setLoading(true)
      try {
        const res = await getOpenApiPage({
          current: page,
          size: pageSize,
          keyword: keyword.trim() || undefined,
          enable: enableFilter === 'all' ? undefined : enableFilter === 'true',
        })
        setData(res.data.records)
        setTotal(res.data.total)
      } catch (error) {
        message.error((error as Error).message)
      } finally {
        setLoading(false)
      }
    },
    [current, size, keyword, enableFilter, message],
  )

  useEffect(() => {
    void fetchData()
  }, [fetchData])

  const handleSearch = () => {
    if (current !== 1) {
      setCurrent(1)
    } else {
      void fetchData(1, size)
    }
  }

  const handleReset = () => {
    setKeyword('')
    setEnableFilter('all')
    setCurrent(1)
  }

  const openCreateModal = () => {
    setEditing(null)
    form.resetFields()
    form.setFieldsValue({
      apiMethod: 'POST',
      apiAuth: false,
      enable: false,
      handlerType: 0,
      apiDataMake: 0,
      apiAppIdField: 'appId',
      apiTimestampField: 'timestamp',
      apiBizContent: 'biz_content',
    })
    setModalOpen(true)
  }

  const openEditModal = (record: OpenApiItem) => {
    setEditing(record)
    form.resetFields()
    form.setFieldsValue(record)
    setModalOpen(true)
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      setSubmitting(true)
      if (editing?.fid != null) {
        await updateOpenApi({ ...values, fid: editing.fid })
        message.success('修改成功')
      } else {
        await createOpenApi(values)
        message.success('新增成功')
      }
      setModalOpen(false)
      void fetchData()
    } catch (error) {
      if (error instanceof Error) {
        message.error(error.message)
      }
    } finally {
      setSubmitting(false)
    }
  }

  const handleDelete = async (fid?: number) => {
    if (fid == null) return
    try {
      await deleteOpenApi(fid)
      message.success('删除成功')
      if (data.length === 1 && current > 1) {
        setCurrent(current - 1)
      } else {
        void fetchData()
      }
    } catch (error) {
      message.error((error as Error).message)
    }
  }

  const columns: TableColumnsType<OpenApiItem> = [
    { title: '接口编码', dataIndex: 'apiNo', width: 160, ellipsis: true },
    { title: '接口名称', dataIndex: 'apiName', width: 180, ellipsis: true },
    { title: '接口Path', dataIndex: 'apiPath', ellipsis: true },
    {
      title: '请求方式',
      dataIndex: 'apiMethod',
      width: 100,
      render: (value?: string) =>
        value ? <Tag color={METHOD_COLORS[value] ?? 'default'}>{value}</Tag> : '-',
    },
    {
      title: '执行类型',
      dataIndex: 'handlerType',
      width: 130,
      render: (value?: number) => (value == null ? '-' : HANDLER_TYPE_MAP[value] ?? value),
    },
    {
      title: '启用',
      dataIndex: 'enable',
      width: 90,
      render: (value?: boolean) => (
        <Tag color={value ? 'success' : 'default'}>{value ? '启用' : '停用'}</Tag>
      ),
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      width: 180,
      render: (value?: string) => formatTime(value),
    },
    {
      title: '操作',
      key: 'action',
      width: 140,
      fixed: 'right',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" onClick={() => openEditModal(record)}>
            编辑
          </Button>
          <Popconfirm
            title="确认删除该开放接口吗？"
            okText="确认"
            cancelText="取消"
            onConfirm={() => handleDelete(record.fid)}
          >
            <Button type="link" size="small" danger>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <Card className="page-card" title="开放接口">
      <Space wrap style={{ marginBottom: 16 }}>
        <Input
          allowClear
          style={{ width: 260 }}
          placeholder="接口编码 / 名称 / Path"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          onPressEnter={handleSearch}
        />
        <Select
          style={{ width: 120 }}
          value={enableFilter}
          options={ENABLE_OPTIONS}
          onChange={(value) => setEnableFilter(value)}
        />
        <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
          查询
        </Button>
        <Button icon={<ReloadOutlined />} onClick={handleReset}>
          重置
        </Button>
        <Button type="primary" icon={<PlusOutlined />} onClick={openCreateModal}>
          新增接口
        </Button>
      </Space>

      <Table
        rowKey="fid"
        loading={loading}
        columns={columns}
        dataSource={data}
        scroll={{ x: 1100 }}
        pagination={{
          current,
          pageSize: size,
          total,
          showSizeChanger: true,
          showTotal: (t) => `共 ${t} 条`,
          onChange: (page, pageSize) => {
            setCurrent(page)
            setSize(pageSize)
          },
        }}
      />

      <Modal
        title={editing ? '编辑开放接口' : '新增开放接口'}
        open={modalOpen}
        width={820}
        forceRender
        confirmLoading={submitting}
        okText="保存"
        cancelText="取消"
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
      >
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                label="接口编码"
                name="apiNo"
                rules={[{ required: true, message: '请输入接口编码' }]}
              >
                <Input placeholder="如：user_query" maxLength={50} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                label="接口名称"
                name="apiName"
                rules={[{ required: true, message: '请输入接口名称' }]}
              >
                <Input placeholder="请输入接口名称" maxLength={100} />
              </Form.Item>
            </Col>
            <Col span={16}>
              <Form.Item
                label="接口Path"
                name="apiPath"
                rules={[{ required: true, message: '请输入接口Path' }]}
              >
                <Input placeholder="如：/open/api/user/query" maxLength={255} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="请求方式" name="apiMethod">
                <Select
                  options={['GET', 'POST', 'PUT', 'DELETE', 'PATCH'].map((v) => ({
                    label: v,
                    value: v,
                  }))}
                />
              </Form.Item>
            </Col>
            <Col span={24}>
              <Form.Item label="接口描述" name="apiDesc">
                <Input.TextArea rows={2} maxLength={255} placeholder="请输入接口描述" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="启用" name="enable" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="身份验证" name="apiAuth" valuePropName="checked">
                <Switch />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="执行类型" name="handlerType">
                <Select
                  options={[
                    { label: '业务流程', value: 0 },
                    { label: '代码', value: 1 },
                    { label: '指定系统方法', value: 2 },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="执行标识" name="handlerMark">
                <Input maxLength={255} placeholder="如：流程编码 / Bean方法名" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="结果表达式" name="apiResultExp">
                <Input maxLength={255} placeholder="如：data.result" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="签名方式" name="apiSign">
                <Input maxLength={30} placeholder="如：MD5 / RSA" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="已签名字段" name="apiSignedField">
                <Input maxLength={50} placeholder="如：sign" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="需验签字段" name="apiVerifyFields">
                <Input maxLength={255} placeholder="多个字段用逗号分隔" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="APPID 字段" name="apiAppIdField">
                <Input maxLength={50} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="验签时间戳字段" name="apiTimestampField">
                <Input maxLength={50} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="签名解析业务字段" name="apiBizContent">
                <Input maxLength={50} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="签名数据组装方式" name="apiDataMake">
                <Select
                  options={[
                    { label: 'Map', value: 0 },
                    { label: 'String', value: 1 },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="加密方式" name="apiEncipher">
                <Input maxLength={255} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="加密字段" name="apiEncipherField">
                <Input maxLength={255} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="应用加密字段" name="appEncipherField">
                <Input maxLength={255} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="应用加密数据" name="appEncipherDatal">
                <Input maxLength={255} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="应用加密Header" name="appEncipherHeader">
                <Input maxLength={255} />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>
    </Card>
  )
}
