import { useState, useCallback, useMemo } from 'react';
import './App.css';
import {
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  Container,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Typography,
  Alert,
  Chip,
  Divider,
  Paper,
  Fade,
} from '@mui/material';
// Icons removed - using text alternatives
import axios from 'axios';

// Constants
const TONE_OPTIONS = [
  { value: '', label: 'Auto-detect' },
  { value: 'professional', label: 'Professional' },
  { value: 'casual', label: 'Casual' },
  { value: 'friendly', label: 'Friendly' },
  { value: 'formal', label: 'Formal' },
];

const LANGUAGE_OPTIONS = [
  { value: '', label: 'Auto-detect' },
  { value: 'English', label: 'English' },
  { value: 'Spanish', label: 'Spanish' },
  { value: 'French', label: 'French' },
  { value: 'German', label: 'German' },
  { value: 'Italian', label: 'Italian' },
  { value: 'Portuguese', label: 'Portuguese' },
  { value: 'Japanese', label: 'Japanese' },
  { value: 'Chinese', label: 'Chinese' },
];

const LENGTH_OPTIONS = [
  { value: 0, label: 'Auto-detect', description: 'Let AI decide optimal length' },
  { value: 50, label: 'Short', description: 'Under 50 words' },
  { value: 100, label: 'Medium', description: '50-100 words' },
  { value: 200, label: 'Detailed', description: '100-200 words' },
  { value: 300, label: 'Comprehensive', description: 'Over 200 words' },
];

// Custom Hook for API calls
const useEmailGenerator = () => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const generateReply = useCallback(async (emailData) => {
    setLoading(true);
    setError('');
    
    try {
      const response = await axios.post(
        'http://localhost:8080/api/email-generator/generate',
        emailData,
        {
          timeout: 30000, // 30 second timeout
          headers: {
            'Content-Type': 'application/json',
          },
        }
      );
      
      return typeof response.data === 'string' 
        ? response.data 
        : JSON.stringify(response.data, null, 2);
    } catch (err) {
      const errorMessage = err.response?.data?.message || 
                          err.message || 
                          'Failed to generate email reply. Please try again.';
      setError(errorMessage);
      throw new Error(errorMessage);
    } finally {
      setLoading(false);
    }
  }, []);

  return { generateReply, loading, error };
};

// Form Section Component
const FormSection = ({ 
  emailContent, 
  setEmailContent, 
  tone, 
  setTone, 
  language, 
  setLanguage,
  length,
  setLength,
  onSubmit, 
  loading 
}) => {
  const isFormValid = useMemo(() => 
    emailContent?.trim().length > 10, [emailContent]
  );

  return (
    <Card elevation={2}>
      <CardContent sx={{ p: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
          <Typography variant="h6" component="h2">
            Email Configuration
          </Typography>
        </Box>

        <TextField
          fullWidth
          multiline
          minRows={6}
          maxRows={12}
          variant="outlined"
          label="Original Email Content"
          placeholder="Paste the email you want to reply to here..."
          value={emailContent}
          onChange={(e) => setEmailContent(e.target.value)}
          error={emailContent.length > 0 && emailContent.trim().length < 10}
          helperText={
            emailContent.length > 0 && emailContent.trim().length < 10
              ? 'Email content must be at least 10 characters'
              : `${emailContent.length} characters`
          }
          sx={{ mb: 3 }}
        />

        <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', md: '1fr 1fr 1fr' } }}>
          <FormControl fullWidth>
            <InputLabel>Tone</InputLabel>
            <Select
              value={tone}
              label="Tone"
              onChange={(e) => setTone(e.target.value)}
            >
              {TONE_OPTIONS.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  {option.label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>Language</InputLabel>
            <Select
              value={language}
              label="Language"
              onChange={(e) => setLanguage(e.target.value)}
            >
              {LANGUAGE_OPTIONS.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  {option.label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>Response Length</InputLabel>
            <Select
              value={length}
              label="Response Length"
              onChange={(e) => setLength(e.target.value)}
            >
              {LENGTH_OPTIONS.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  <Box>
                    <Typography variant="body2">{option.label}</Typography>
                    <Typography variant="caption" color="text.secondary">
                      {option.description}
                    </Typography>
                  </Box>
                </MenuItem>
              ))}
            </Select>
          </FormControl>
        </Box>

        <Box sx={{ mt: 3, display: 'flex', gap: 2, alignItems: 'center' }}>
          <Button
            variant="contained"
            onClick={onSubmit}
            disabled={!isFormValid || loading}
            fullWidth
            size="large"
            sx={{ py: 1.5 }}
          >
            {loading ? (
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <CircularProgress size={20} />
                Generating Reply...
              </Box>
            ) : (
              'Generate Reply'
            )}
          </Button>
          
          <Button
            onClick={() => setEmailContent('')}
            disabled={!emailContent || loading}
            color="secondary"
            variant="outlined"
            sx={{ minWidth: 100 }}
          >
            Clear
          </Button>
        </Box>
      </CardContent>
    </Card>
  );
};

// Results Section Component
const ResultsSection = ({ generatedReply, onCopy }) => {
  const hasPlaceholders = useMemo(() => 
    generatedReply?.includes('[') && generatedReply?.includes(']'), 
    [generatedReply]
  );

  if (!generatedReply) return null;

  return (
    <Fade in={true}>
      <Card elevation={2}>
        <CardContent sx={{ p: 3 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', mb: 2 }}>
            <Typography variant="h6" component="h3">
              Generated Reply
            </Typography>
            <Button
              variant="outlined"
              onClick={onCopy}
              size="small"
            >
              Copy to Clipboard
            </Button>
          </Box>

          {hasPlaceholders && (
            <Alert severity="info" sx={{ mb: 2 }}>
              <Typography variant="body2">
                This email contains decision placeholders (text in [brackets]). 
                Please review and fill in the required information before sending.
              </Typography>
            </Alert>
          )}

          <Paper variant="outlined" sx={{ p: 2 }}>
            <TextField
              fullWidth
              multiline
              minRows={6}
              variant="standard"
              value={generatedReply}
              InputProps={{
                readOnly: true,
                disableUnderline: true,
                sx: { 
                  fontFamily: 'monospace',
                  fontSize: '0.9rem',
                  lineHeight: 1.6,
                }
              }}
            />
          </Paper>

          <Box sx={{ mt: 2, display: 'flex', gap: 1, flexWrap: 'wrap' }}>
            <Chip 
              size="small" 
              label={`${generatedReply.split(' ').length} words`} 
              variant="outlined" 
            />
            <Chip 
              size="small" 
              label={`${generatedReply.length} characters`} 
              variant="outlined" 
            />
            {hasPlaceholders && (
              <Chip 
                size="small" 
                label="Contains placeholders" 
                color="warning" 
                variant="outlined" 
              />
            )}
          </Box>
        </CardContent>
      </Card>
    </Fade>
  );
};

// Main App Component
function App() {
  // Form state
  const [emailContent, setEmailContent] = useState('');
  const [tone, setTone] = useState('');
  const [language, setLanguage] = useState('');
  const [length, setLength] = useState(0);
  
  // Results state
  const [generatedReply, setGeneratedReply] = useState('');
  const [copySuccess, setCopySuccess] = useState(false);

  // Custom hook
  const { generateReply, loading, error } = useEmailGenerator();

  // Handlers
  const handleSubmit = useCallback(async () => {
    try {
      const requestData = {
        emailContent: emailContent.trim(),
        tone: tone || undefined,
        language: language || undefined,
        length: length || undefined,
      };

      const reply = await generateReply(requestData);
      setGeneratedReply(reply);
    } catch (err) {
      console.error('Generation failed:', err);
    }
  }, [emailContent, tone, language, length, generateReply]);

  const handleCopy = useCallback(async () => {
    try {
      await navigator.clipboard.writeText(generatedReply);
      setCopySuccess(true);
      setTimeout(() => setCopySuccess(false), 2000);
    } catch (err) {
      console.error('Failed to copy:', err);
    }
  }, [generatedReply]);

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      {/* Header */}
      <Box sx={{ textAlign: 'center', mb: 4 }}>
        <Typography 
          variant="h3" 
          component="h1" 
          gutterBottom 
          sx={{ 
            fontWeight: 'bold',
            background: 'linear-gradient(45deg, #2196F3 30%, #21CBF3 90%)',
            backgroundClip: 'text',
            textFillColor: 'transparent',
            WebkitBackgroundClip: 'text',
            WebkitTextFillColor: 'transparent',
          }}
        >
          Mailify - AI-powered Email Assistant

        </Typography>
        <Typography variant="h6" color="text.secondary" sx={{ mb: 2 }}>
          Generate intelligent, contextual email replies with AI assistance
        </Typography>
        <Divider sx={{ maxWidth: 200, mx: 'auto' }} />
      </Box>

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }} onClose={() => {}}>
          {error}
        </Alert>
      )}

      {/* Copy Success Alert */}
      {copySuccess && (
        <Alert severity="success" sx={{ mb: 3 }}>
          Reply copied to clipboard!
        </Alert>
      )}

      {/* Form Section */}
      <FormSection
        emailContent={emailContent}
        setEmailContent={setEmailContent}
        tone={tone}
        setTone={setTone}
        language={language}
        setLanguage={setLanguage}
        length={length}
        setLength={setLength}
        onSubmit={handleSubmit}
        loading={loading}
      />

      {/* Results Section */}
      {generatedReply && (
        <Box sx={{ mt: 4 }}>
          <ResultsSection
            generatedReply={generatedReply}
            onCopy={handleCopy}
          />
        </Box>
      )}

      {/* Footer */}
      <Box sx={{ mt: 6, textAlign: 'center' }}>
        <Typography variant="caption" color="text.secondary">
          Powered by AI • Generate professional email replies instantly
        </Typography>
      </Box>
    </Container>
  );
}

export default App;