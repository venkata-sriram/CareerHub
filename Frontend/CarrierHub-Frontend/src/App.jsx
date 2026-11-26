
import './App.css'
import Navbar from './components/Navbar'
import Home from './pages/Home'
import Login from './pages/Login'
import Jobs from './pages/Jobs'
import Register from './pages/Register'
import {AuthProvider} from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import CreateJob from './pages/CreateJob'
import MyApplications from './pages/MyApplications'
import EmployerApplications from './pages/EmployerApplications'
import { BrowserRouter,Routes,Route } from 'react-router-dom'

function App() {
  

  return (
    <AuthProvider>
      <BrowserRouter>
        <Navbar/>

        <Routes>
          <Route path="/" element ={<Home/>}/>
          <Route path="/jobs" element = {<ProtectedRoute><Jobs/></ProtectedRoute>}/>
          <Route path='/create-job' element ={<ProtectedRoute requiredRole="EMPLOYER"><CreateJob/></ProtectedRoute>}/> 
           
            
          <Route path="/login" element ={<Login/>}/>
          <Route path="/register" element = {<Register/>}/>
          <Route path='/my-applications' element = {<ProtectedRoute requiredRole="JOB_SEEKER"><MyApplications/></ProtectedRoute>}/>
          <Route path='/employer-applications' element = {<ProtectedRoute requiredRole="EMPLOYER"><EmployerApplications/></ProtectedRoute>}/>
        </Routes>
      </BrowserRouter>
      </AuthProvider>

             
  )
}

export default App
