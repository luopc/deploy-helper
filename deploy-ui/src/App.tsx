import { useState } from 'react';
import { Layout, Typography, Space } from 'antd';
import TaskSubmissionForm from './components/TaskSubmissionForm';
import TaskList from './components/TaskList';
import './App.css';

const { Header, Content } = Layout;
const { Title } = Typography;

function App() {
  const [refreshTrigger, setRefreshTrigger] = useState(0);

  const handleTaskSubmitted = () => {
    setRefreshTrigger(prev => prev + 1);
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{ background: '#fff', padding: '0 24px', boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
        <Title level={2} style={{ margin: '14px 0', color: '#1890ff' }}>
          Deploy Helper
        </Title>
      </Header>
      <Content style={{ padding: '24px', backgroundColor: '#f0f2f5' }}>
        <div style={{ maxWidth: 1200, margin: '0 auto' }}>
          <Space direction="vertical" style={{ width: '100%' }} size="large">
            <TaskSubmissionForm onTaskSubmitted={handleTaskSubmitted} />
            <TaskList refreshTrigger={refreshTrigger} />
          </Space>
        </div>
      </Content>
    </Layout>
  );
}

export default App;
