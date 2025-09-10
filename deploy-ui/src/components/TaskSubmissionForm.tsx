import React, { useState, useEffect } from 'react';
import { Form, Select, Input, Button, Card, message, Row, Col, InputNumber } from 'antd';
import { taskApi } from '../services/api';
import type { TaskDefinition, TaskSubmissionRequest } from '../types';

const { Option } = Select;
const { TextArea } = Input;

interface TaskSubmissionFormProps {
  onTaskSubmitted: () => void;
}

const TaskSubmissionForm: React.FC<TaskSubmissionFormProps> = ({ onTaskSubmitted }) => {
  const [form] = Form.useForm();
  const [taskDefinitions, setTaskDefinitions] = useState<TaskDefinition[]>([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    loadTaskDefinitions();
  }, []);

  const loadTaskDefinitions = async () => {
    try {
      setLoading(true);
      const definitions = await taskApi.getTaskDefinitions();
      setTaskDefinitions(definitions);
    } catch (error) {
      message.error('Failed to load task definitions');
      console.error('Error loading task definitions:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (values: TaskSubmissionRequest) => {
    try {
      setSubmitting(true);
      await taskApi.submitTask(values);
      message.success('Task submitted successfully');
      form.resetFields();
      onTaskSubmitted();
    } catch (error) {
      message.error('Failed to submit task');
      console.error('Error submitting task:', error);
    } finally {
      setSubmitting(false);
    }
  };

  const selectedTaskDefinition = taskDefinitions.find(
    td => td.taskName === form.getFieldValue('taskName')
  );

  return (
    <Card title="Submit Deployment Task" style={{ marginBottom: 24 }}>
      <Form
        form={form}
        layout="vertical"
        onFinish={handleSubmit}
        disabled={submitting}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="taskName"
              label="Task Name"
              rules={[{ required: true, message: 'Please select a task name' }]}
            >
              <Select
                placeholder="Select a task to execute"
                loading={loading}
                onChange={() => form.setFieldsValue({ taskName: form.getFieldValue('taskName') })}
              >
                {taskDefinitions.map(definition => (
                  <Option key={definition.taskName} value={definition.taskName}>
                    {definition.taskName}
                  </Option>
                ))}
              </Select>
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="version"
              label="Version Number"
              rules={[{ required: true, message: 'Please enter a version number' }]}
            >
              <Input placeholder="e.g., 1.0.0, v2.1.3" />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={8}>
            <Form.Item
              name="timeoutStrategy"
              label="Timeout & Failure Strategy"
              rules={[{ required: true, message: 'Please select a strategy' }]}
            >
              <Select placeholder="Select failure handling strategy">
                <Option value="CANCEL">Cancel on Failure</Option>
                <Option value="RETRY">Retry on Failure</Option>
              </Select>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item
              name="timeoutHours"
              label="Custom Timeout (Hours)"
              extra="Leave empty to use default timeout"
            >
              <InputNumber
                min={1}
                max={24}
                placeholder="e.g., 2"
                style={{ width: '100%' }}
              />
            </Form.Item>
          </Col>
          <Col span={8}>
            {selectedTaskDefinition && (
              <div style={{ marginTop: 32, fontSize: 12, color: '#666' }}>
                Default timeout: {selectedTaskDefinition.timeoutMinutes} minutes
              </div>
            )}
          </Col>
        </Row>

        <Form.Item
          name="parameters"
          label="Task Parameters"
          extra="Enter parameters in key=value format, separated by commas. e.g., enableValuation=true, enableStressTest=false, valuationServer=192.168.0.134, reqPoolSize=30"
        >
          <TextArea
            rows={4}
            placeholder="enableValuation=true, enableStressTest=false, valuationServer=192.168.0.134, reqPoolSize=30"
          />
        </Form.Item>

        {selectedTaskDefinition && (
          <div style={{ marginBottom: 16, padding: 12, backgroundColor: '#f5f5f5', borderRadius: 6 }}>
            <strong>Task Description:</strong> {selectedTaskDefinition.description}
            <br />
            <strong>Command Template:</strong> {selectedTaskDefinition.commandTemplate}
          </div>
        )}

        <Form.Item>
          <Button type="primary" htmlType="submit" loading={submitting} size="large">
            Submit Task
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
};

export default TaskSubmissionForm;