import {use} from 'echarts/core';
import {CanvasRenderer, SVGRenderer} from 'echarts/renderers';
import {BarChart, LineChart, PieChart, ScatterChart} from 'echarts/charts';
import {
  TitleComponent,     // 标题组件
  TooltipComponent,              // 提示框组件
  GridComponent,           // 网格组件
  LegendComponent,           // 图例组件
  DataZoomComponent,     // 数据区域缩放组件
  ToolboxComponent,     // 工具箱组件
  MarkPointComponent,   // 标记点组件
  MarkLineComponent,  // 标记线组件
  MarkAreaComponent,  // 标记区域组件
  TimelineComponent,    // 时间轴组件
  AxisPointerComponent,   // 坐标轴指示器组件
} from 'echarts/components';

use([
  CanvasRenderer,
  SVGRenderer,
  BarChart,
  LineChart,
  PieChart,
  ScatterChart,
  TitleComponent,
  TooltipComponent,
  GridComponent,
  LegendComponent,
  DataZoomComponent,
  ToolboxComponent,
  MarkPointComponent,
  MarkLineComponent,
  MarkAreaComponent,
  TimelineComponent,
  AxisPointerComponent,
]);

