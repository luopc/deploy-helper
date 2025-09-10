import React, { useState, useEffect } from 'react';
import { Table, Card, Tag, Button, Modal, message, Space, Tooltip } from 'antd';
import { ReloadOutlined, EyeOutlined, StopOutlined } from '@ant-design/icons';
import { taskApi } from '../services/api';
import type { TaskResponse } from '../types';
import { TaskStatus } from '../types';
import dayjs from 'dayjs';

interface TaskListProps {
  refreshTrigger: number;
}

const TaskList: React.FC<TaskListProps> = ({ refreshTrigger }) => {
  const [tasks, setTasks] = useState<TaskResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [logModalVisible, setLogModalVisible] = useState(false);
  const [selectedTask, setSelectedTask] = useState<TaskResponse | null>(null);

  useEffect(() => {
    loadTasks();
  }, [refreshTrigger]);

  const loadTasks = async () => {
    try {
      setLoading(true);
      const allTasks = await taskApi.getAllTasks();
      setTasks(allTasks);
    } catch (error) {
      message.error('Failed to load tasks');
      console.error('Error loading tasks:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCancelTask = async (taskId: number) => {
    try {
      await taskApi.cancelTask(taskId);
      message.success('Task cancelled successfully');
      loadTasks();
    } catch (error) {
      message.error('Failed to cancel task');
      console.error('Error cancelling task:', error);
    }
  };

  const showTaskLog = (task: TaskResponse) => {
    setSelectedTask(task);
    setLogModalVisible(true);
  };

  const getStatusTag = (status: TaskStatus) => {
    const statusConfig = {
      [TaskStatus.PENDING]: { color: 'blue', text: 'Pending' },
      [TaskStatus.RUNNING]: { color: 'orange', text: 'Running' },
      [TaskStatus.COMPLETED]: { color: 'green', text: 'Completed' },
      [TaskStatus.FAILED]: { color: 'red', text: 'Failed' },
      [TaskStatus.CANCELLED]: { color: 'default', text: 'Cancelled' },
    };

    const config = statusConfig[status];
    return <Tag color={config.color}>{config.text}</Tag>;
  };

  const formatDuration = (startTime?: string, endTime?: string) => {
    if (!startTime) return '-';
    
    const start = dayjs(startTime);
    const end = endTime ? dayjs(endTime) : dayjs();
    const duration = end.diff(start, 'second');
    
    if (duration < 60) {
      return `${duration}s`;
    } else if (duration < 3600) {
      return `${Math.floor(duration / 60)}m ${duration % 60}s`;
    } else {
      const hours = Math.floor(duration / 3600);
      const minutes = Math.floor((duration % 3600) / 60);
      return `${hours}h ${minutes}m`;
    }
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80,
    },
    {
      title: 'Task Name',
      dataIndex: 'taskName',
      key: 'taskName',
      width: 200,
    },
    {
      title: 'Version',
      dataIndex: 'version',
      key: 'version',
      width: 120,
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      width: 120,
      render: (status: TaskStatus) => getStatusTag(status),
    },
    {
      title: 'Strategy',
      dataIndex: 'timeoutStrategy',
      key: 'timeoutStrategy',
      width: 100,
    },
    {
      title: 'Created',
      dataIndex: 'createdAt',
      key: 'createdAt',
      width: 160,
      render: (time: string) => dayjs(time).format('MM-DD HH:mm:ss'),
    },
    {
      title: 'Duration',
      key: 'duration',
      width: 100,
      render: (record: TaskResponse) => formatDuration(record.startedAt, record.completedAt),
    },
    {
      title: 'Retry',
      dataIndex: 'retryCount',
      key: 'retryCount',
      width: 80,
      render: (count: number) => count > 0 ? count : '-',
    },
    {
      title: 'Timeout',
      key: 'timeout',
      width: 100,
      render: (record: TaskResponse) => {
        if (record.timeoutHours) {
          return `${record.timeoutHours}h (custom)`;
        }
        return 'Default';
      },
    },
    {
      title: 'Actions',
      key: 'actions',
      width: 150,
      render: (record: TaskResponse) => (
        <Space>
          <Tooltip title="View Logs">
            <Button
              type="text"
              icon={<EyeOutlined />}
              onClick={() => showTaskLog(record)}
            />
          </Tooltip>
          {record.status === TaskStatus.PENDING && (
            <Tooltip title="Cancel Task">
              <Button
                type="text"
                danger
                icon={<StopOutlined />}
                onClick={() => handleCancelTask(record.id)}
              />
            </Tooltip>
          )}
        </Space>
      ),
    },
  ];

  return (
    <>
      <Card
        title="Task Execution Monitor"
        extra={
          <Button
            icon={<ReloadOutlined />}
            onClick={loadTasks}
            loading={loading}
          >
            Refresh
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={tasks}
          rowKey="id"
          loading={loading}
          pagination={{
            pageSize: 10,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total, range) => `${range[0]}-${range[1]} of ${total} tasks`,
          }}
          scroll={{ x: 1200 }}
        />
      </Card>

      <Modal
        title={`Task Execution Log - ${selectedTask?.taskName} (ID: ${selectedTask?.id})`}
        open={logModalVisible}
        onCancel={() => setLogModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setLogModalVisible(false)}>
            Close
          </Button>,
        ]}
        width={800}
      >
        {selectedTask && (
          <div>
            <div style={{ marginBottom: 16 }}>
              <strong>Status:</strong> {getStatusTag(selectedTask.status)}
              <span style={{ marginLeft: 16 }}>
                <strong>Version:</strong> {selectedTask.version}
              </span>
              <span style={{ marginLeft: 16 }}>
                <strong>Strategy:</strong> {selectedTask.timeoutStrategy}
              </span>
              {selectedTask.timeoutHours && (
                <span style={{ marginLeft: 16 }}>
                  <strong>Timeout:</strong> {selectedTask.timeoutHours} hours (custom)
                </span>
              )}
            </div>
            
            {selectedTask.parameters && (
              <div style={{ marginBottom: 16 }}>
                <strong>Parameters:</strong>
                <pre style={{ backgroundColor: '#f5f5f5', padding: 8, marginTop: 4 }}>
                  {selectedTask.parameters}
                </pre>
              </div>
            )}

            <div style={{ marginBottom: 16 }}>
              <strong>Execution Log:</strong>
              <pre
                style={{
                  backgroundColor: '#1e1e1e',
                  color: '#ffffff',
                  padding: 12,
                  maxHeight: 300,
                  overflow: 'auto',
                  marginTop: 4,
                  fontSize: 12,
                  lineHeight: 1.4,
                }}
              >
                {selectedTask.executionLog || 'No execution log available'}
              </pre>
            </div>

            {selectedTask.errorMessage && (
              <div style={{ marginBottom: 16 }}>
                <strong>Error Message:</strong>
                <pre style={{ backgroundColor: '#fff2f0', color: '#cf1322', padding: 8, marginTop: 4 }}>
                  {selectedTask.errorMessage}
                </pre>
              </div>
            )}
          </div>
        )}
      </Modal>
    </>
  );
};

export default TaskList;